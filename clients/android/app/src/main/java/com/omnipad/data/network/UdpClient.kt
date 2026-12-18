package com.omnipad.data.network

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean

class UdpClient {

    private data class ActiveSocket(
        val socket: DatagramSocket,
        val serverAddress: InetAddress,
        val serverPort: Int
    )

    private val stateLock = Any()
    private val lifecycleMutex = Mutex()
    private val isClosed = AtomicBoolean(false)

    private var connection: ActiveSocket? = null

    companion object {
        private const val MAX_UDP_PACKET_SIZE = 2048

        // One extra byte lets us detect packets larger than the limit.
        private const val RECEIVE_BUFFER_SIZE = MAX_UDP_PACKET_SIZE + 1

        private const val RECEIVE_TIMEOUT_MS = 1000
    }

    suspend fun connect(host: String, port: Int) {
        lifecycleMutex.withLock {
            var installedConnection: ActiveSocket? = null
            var previousConnection: ActiveSocket? = null

            try {
                withContext(Dispatchers.IO) {
                    require(host.isNotBlank()) {
                        "Server host cannot be empty."
                    }

                    require(port in 1..65535) {
                        "Invalid server port."
                    }

                    check(!isClosed.get()) {
                        "UDP client has been closed."
                    }

                    val address = InetAddress.getByName(host)

                    // DNS resolution is blocking, so check cancellation afterward.
                    currentCoroutineContext().ensureActive()

                    val newSocket = DatagramSocket()
                    val newConnection = ActiveSocket(
                        socket = newSocket,
                        serverAddress = address,
                        serverPort = port
                    )

                    var installed = false

                    try {
                        newSocket.soTimeout = RECEIVE_TIMEOUT_MS

                        currentCoroutineContext().ensureActive()

                        previousConnection = synchronized(stateLock) {
                            check(!isClosed.get()) {
                                "UDP client has been closed."
                            }

                            val previous = connection
                            connection = newConnection
                            installed = true

                            previous
                        }

                        installedConnection = newConnection

                    } finally {
                        // Never leak a socket that wasn't installed.
                        if (!installed) {
                            newSocket.close()
                        }
                    }
                }

                Log.i(
                    "OmniPadUDP",
                    "UDP socket created."
                )

                // Replacement succeeded. Now close the previous socket.
                previousConnection?.socket?.close()

            } catch (error: Throwable) {
                val candidate = installedConnection

                if (candidate != null) {
                    synchronized(stateLock) {
                        if (connection === candidate) {
                            connection = if (isClosed.get()) {
                                null
                            } else {
                                previousConnection
                            }
                        }
                    }

                    candidate.socket.close()

                    // If close() happened concurrently, the old socket
                    // must not be left detached and open.
                    if (isClosed.get()) {
                        previousConnection?.socket?.close()
                    }
                }

                throw error
            }
        }
    }

    suspend fun send(data: ByteArray) {
        require(data.size <= MAX_UDP_PACKET_SIZE) {
            "UDP packet exceeds maximum size of $MAX_UDP_PACKET_SIZE bytes."
        }
        withContext(Dispatchers.IO) {
            val activeConnection = synchronized(stateLock) {
                check(!isClosed.get()) {
                    "UDP client has been closed."
                }

                connection ?: error("UDP client is not connected.")
            }

            val packet = DatagramPacket(
                data,
                data.size,
                activeConnection.serverAddress,
                activeConnection.serverPort
            )

            activeConnection.socket.send(packet)
        }
    }

    suspend fun receive(): ByteArray {
        return withContext(Dispatchers.IO) {
            val activeConnection = synchronized(stateLock) {
                check(!isClosed.get()) {
                    "UDP client has been closed."
                }

                connection ?: error("UDP client is not connected.")
            }

            val buffer = ByteArray(RECEIVE_BUFFER_SIZE)
            val packet = DatagramPacket(buffer, buffer.size)

            activeConnection.socket.receive(packet)
            if (packet.length > MAX_UDP_PACKET_SIZE) {
                throw SocketTimeoutException(
                    "Received UDP packet exceeding maximum size of " +
                            "$MAX_UDP_PACKET_SIZE bytes."
                )
            }

            // Don't deliver data from a socket that has been replaced.
            val isCurrentConnection = synchronized(stateLock) {
                !isClosed.get() && connection === activeConnection
            }

            if (!isCurrentConnection) {
                throw SocketException(
                    "UDP socket was replaced or closed."
                )
            }

            if (
                packet.address != activeConnection.serverAddress ||
                packet.port != activeConnection.serverPort
            ) {
                throw SocketTimeoutException(
                    "Received UDP packet from an unexpected source."
                )
            }

            packet.data.copyOf(packet.length)
        }
    }

    private fun detachAndCloseConnection() {
        synchronized(stateLock) {
            val previousConnection = connection
            connection = null
            previousConnection?.socket?.close()
        }
    }

    suspend fun disconnect() {
        lifecycleMutex.withLock {
            detachAndCloseConnection()
        }
    }

    fun close() {
        if (!isClosed.compareAndSet(false, true)) {
            return
        }

        // Don't wait for lifecycleMutex here.
        detachAndCloseConnection()
    }
}