package com.omnipad.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import android.util.Log

class UdpClient {

    private var socket: DatagramSocket? = null
    private var serverAddress: InetAddress? = null
    private var serverPort: Int = 0

    companion object {
        private const val RECEIVE_BUFFER_SIZE = 2048
        private const val RECEIVE_TIMEOUT_MS = 1000
    }

    suspend fun connect(host: String, port: Int) {
        withContext(Dispatchers.IO) {
            require(port in 1..65535) {
                "Invalid server port"
            }

            val address = InetAddress.getByName(host)
            val newSocket = DatagramSocket()
            Log.i("OmniPadUDP", "UDP socket created: ${newSocket.localPort}")

            newSocket.soTimeout = RECEIVE_TIMEOUT_MS

            socket?.close()

            socket = newSocket
            serverAddress = address
            serverPort = port
        }
    }

    suspend fun send(message: String) {
        send(message.toByteArray(Charsets.UTF_8))
    }

    suspend fun send(data: ByteArray) {
        withContext(Dispatchers.IO) {
            val activeSocket = socket
                ?: error("UDP client is not connected")

            val address = serverAddress
                ?: error("Server address is unavailable")

            val packet = DatagramPacket(
                data,
                data.size,
                address,
                serverPort
            )

            Log.i(
                "OmniPadUDP",
                "Sending ${data.size} bytes to $address:$serverPort"
            )

            activeSocket.send(packet)

            Log.i(
                "OmniPadUDP",
                "Socket local address: ${activeSocket.localAddress}"
            )

            Log.i(
                "OmniPadUDP",
                "Socket local port: ${activeSocket.localPort}"
            )

            Log.i("OmniPadUDP", "UDP packet sent successfully")
        }
    }

    suspend fun receive(): ByteArray {
        return withContext(Dispatchers.IO) {
            val activeSocket = socket
                ?: error("UDP client is not connected")

            val expectedAddress = serverAddress
                ?: error("Server address is unavailable")

            val expectedPort = serverPort

            while (true) {
                val buffer = ByteArray(RECEIVE_BUFFER_SIZE)
                val packet = DatagramPacket(buffer, buffer.size)

                activeSocket.receive(packet)

                // Ignore packets from unexpected devices.
                if (
                    packet.address == expectedAddress &&
                    packet.port == expectedPort
                ) {
                    return@withContext packet.data.copyOf(packet.length)
                }
            }

            @Suppress("UNREACHABLE_CODE")
            ByteArray(0)
        }
    }

    suspend fun disconnect() {
        withContext(Dispatchers.IO) {
            socket?.close()
            socket = null
            serverAddress = null
            serverPort = 0
        }
    }

    fun close() {
        val activeSocket = socket

        socket = null
        serverAddress = null
        serverPort = 0

        activeSocket?.close()
    }
}