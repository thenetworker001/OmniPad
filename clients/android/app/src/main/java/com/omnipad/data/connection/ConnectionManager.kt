package com.omnipad.data.connection

import com.omnipad.data.network.protocol.ProtocolMessage
import com.omnipad.data.network.protocol.ProtocolMessageType
import com.omnipad.data.network.protocol.ProtocolSerializer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.asStateFlow
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import android.util.Log

class ConnectionManager(
    private val transport: ConnectionTransport,
    private val scope: CoroutineScope
) {

    private val mutex = Mutex()
    private val stateLock = Any()

    private val isClosed = AtomicBoolean(false)

    @Volatile
    private var heartbeatJob: Job? = null

    @Volatile
    private var activeConnectionToken: Any? = null

    private val _connectionState =
        kotlinx.coroutines.flow.MutableStateFlow<ConnectionState>(
            ConnectionState.Disconnected
        )

    val connectionState = _connectionState.asStateFlow()

    companion object {
        private const val HEARTBEAT_INTERVAL_MS = 2_000L
        private const val HEARTBEAT_TIMEOUT_MS = 6_000L
        private const val RECEIVE_RETRY_DELAY_MS = 50L
        private const val HANDSHAKE_TIMEOUT_MS = 3_000L
        private const val HELLO_RETRY_INTERVAL_MS = 1_000L
        private const val TAG = "OmniPadConnection"
    }

    suspend fun connect(device: ServerDevice) {
        mutex.withLock {
            check(!isClosed.get()) {
                "Connection manager has been closed."
            }

            check(_connectionState.value !is ConnectionState.Connected) {
                "Already connected."
            }

            check(_connectionState.value !is ConnectionState.Connecting) {
                "Connection attempt already in progress."
            }

            activeConnectionToken = null
            setState(ConnectionState.Connecting(device.id))

            try {
                require(transport.type in device.supportedTransports) {
                    "${transport.type} is not supported by this device."
                }

                transport.connect(device)

                check(!isClosed.get()) {
                    "Connection manager has been closed."
                }

                val hello = ProtocolSerializer.serialize(
                    ProtocolMessage(
                        type = ProtocolMessageType.HELLO
                    )
                )

                // Wait for HELLO_ACK within a bounded time.
                val handshakeDeadline =
                    System.nanoTime() + HANDSHAKE_TIMEOUT_MS * 1_000_000L

                val retryIntervalNanos =
                    HELLO_RETRY_INTERVAL_MS * 1_000_000L

                var nextHelloAt = 0L
                var handshakeResponse: ProtocolMessage? = null

                while (System.nanoTime() < handshakeDeadline) {
                    val now = System.nanoTime()

                    // Send HELLO immediately, then retry periodically.
                    if (now >= nextHelloAt) {
                        transport.send(hello)
                        nextHelloAt = System.nanoTime() + retryIntervalNanos
                    }

                    val message = try {
                        ProtocolSerializer.deserialize(
                            transport.receive()
                        )
                    } catch (error: SocketTimeoutException) {
                        delay(RECEIVE_RETRY_DELAY_MS)
                        continue
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        // Ignore malformed or unrecognized messages.
                        delay(RECEIVE_RETRY_DELAY_MS)
                        continue
                    }

                    // Ignore valid messages that aren't HELLO_ACK.
                    if (message.type != ProtocolMessageType.HELLO_ACK) {
                        delay(RECEIVE_RETRY_DELAY_MS)
                        continue
                    }

                    // Reject unsupported protocol versions.
                    require(message.version == 1) {
                        "Unsupported protocol version."
                    }

                    handshakeResponse = message
                    break
                }

                requireNotNull(handshakeResponse) {
                    "Handshake timed out waiting for HELLO_ACK."
                }

                synchronized(stateLock) {
                    check(!isClosed.get()) {
                        "Connection manager has been closed."
                    }

                    val connectionToken = Any()
                    activeConnectionToken = connectionToken

                    _connectionState.value =
                        ConnectionState.Connected(
                            ActiveConnection(
                                deviceId = device.id,
                                deviceName = device.name,
                                transportType = transport.type
                            )
                        )

                    heartbeatJob = scope.launch {
                        monitorConnection(connectionToken)
                    }
                }

            } catch (error: CancellationException) {
                activeConnectionToken = null
                cleanupTransport()
                setState(ConnectionState.Disconnected)
                throw error

            } catch (error: Exception) {
                activeConnectionToken = null
                cleanupTransport()

                if (isClosed.get()) {
                    setState(ConnectionState.Disconnected)
                } else {
                    setState(
                        ConnectionState.Error(
                            message = error.message ?: "Connection failed.",
                            canRetry = true
                        )
                    )
                }
            }
        }
    }

    suspend fun disconnect() {
        var heartbeatToJoin: Job? = null

        try {
            mutex.withLock {
                if (isClosed.get()) {
                    return@withLock
                }

                // Invalidate the current connection first.
                activeConnectionToken = null

                heartbeatToJoin = heartbeatJob
                heartbeatJob = null

                // Stop heartbeat before sending DISCONNECT.
                heartbeatToJoin?.cancel()

                if (_connectionState.value is ConnectionState.Disconnected) {
                    return@withLock
                }

                val activeConnection =
                    (_connectionState.value as? ConnectionState.Connected)
                        ?.connection

                if (activeConnection != null) {
                    setState(
                        ConnectionState.Disconnecting(activeConnection)
                    )
                }

                try {
                    // Notify the server before closing the UDP socket.
                    if (activeConnection != null) {
                        val disconnectMessage = ProtocolSerializer.serialize(
                            ProtocolMessage(
                                type = ProtocolMessageType.DISCONNECT
                            )
                        )

                        try {
                            transport.send(disconnectMessage)

                            Log.i(
                                TAG,
                                "Disconnect notification sent to server."
                            )

                        } catch (error: CancellationException) {
                            throw error

                        } catch (error: Exception) {
                            // Notification is best-effort.
                            // Always continue with local transport cleanup.
                            Log.w(
                                TAG,
                                "Could not send disconnect notification.",
                                error
                            )
                        }
                    }

                    // Close the socket regardless of notification success.
                    transport.disconnect()

                    setState(ConnectionState.Disconnected)

                } catch (error: CancellationException) {
                    cleanupTransport()
                    setState(ConnectionState.Disconnected)
                    throw error

                } catch (error: Exception) {
                    setState(
                        ConnectionState.Error(
                            message = error.message ?: "Disconnection failed.",
                            canRetry = true
                        )
                    )
                }
            }

        } finally {
            withContext(NonCancellable) {
                heartbeatToJoin?.join()
            }
        }
    }

    suspend fun send(data: ByteArray) {
        mutex.withLock {
            check(!isClosed.get()) {
                "Connection manager has been closed."
            }

            check(_connectionState.value is ConnectionState.Connected) {
                "Cannot send data: not connected."
            }

            try {
                transport.send(data)

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                activeConnectionToken = null

                val job = heartbeatJob
                heartbeatJob = null
                job?.cancel()

                cleanupTransport()

                if (isClosed.get()) {
                    setState(ConnectionState.Disconnected)
                } else {
                    setState(
                        ConnectionState.Error(
                            message = error.message
                                ?: "Data transmission failed.",
                            canRetry = true
                        )
                    )
                }

                throw error
            }
        }
    }

    private suspend fun monitorConnection(connectionToken: Any) {
        var lastPingAt = 0L
        var lastPongAt = System.nanoTime()

        val heartbeatIntervalNanos =
            HEARTBEAT_INTERVAL_MS * 1_000_000L

        val heartbeatTimeoutNanos =
            HEARTBEAT_TIMEOUT_MS * 1_000_000L

        while (currentCoroutineContext().isActive) {
            val now = System.nanoTime()

            if (now - lastPingAt >= heartbeatIntervalNanos) {
                if (!sendHeartbeatPing(connectionToken)) {
                    return
                }

                lastPingAt = System.nanoTime()
            }

            try {
                val data = transport.receive()

                val message = try {
                    ProtocolSerializer.deserialize(data)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    delay(RECEIVE_RETRY_DELAY_MS)
                    continue
                }

                when {
                    message.version != 1 -> {
                        // Ignore messages using unsupported protocol versions.
                    }

                    message.type == ProtocolMessageType.PONG -> {
                        lastPongAt = System.nanoTime()
                    }

                    else -> {
                        // Ignore valid but unexpected messages.
                    }
                }

            } catch (error: SocketTimeoutException) {
                // No packet arrived during this receive attempt.

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                if (!currentCoroutineContext().isActive) {
                    return
                }

                markConnectionLost(
                    connectionToken,
                    error.message ?: "Connection to server was lost."
                )
                return
            }

            if (!currentCoroutineContext().isActive) {
                return
            }

            if (System.nanoTime() - lastPongAt >= heartbeatTimeoutNanos) {
                markConnectionLost(
                    connectionToken,
                    "Server stopped responding."
                )
                return
            }
        }
    }

    private suspend fun sendHeartbeatPing(
        connectionToken: Any
    ): Boolean {
        val ping = ProtocolSerializer.serialize(
            ProtocolMessage(
                type = ProtocolMessageType.PING
            )
        )

        return mutex.withLock {
            if (
                isClosed.get() ||
                activeConnectionToken !== connectionToken ||
                _connectionState.value !is ConnectionState.Connected
            ) {
                return@withLock false
            }

            try {
                transport.send(ping)
                true

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                if (
                    isClosed.get() ||
                    activeConnectionToken !== connectionToken ||
                    _connectionState.value !is ConnectionState.Connected
                ) {
                    return@withLock false
                }

                cleanupTransport()

                if (
                    isClosed.get() ||
                    activeConnectionToken !== connectionToken
                ) {
                    return@withLock false
                }

                activeConnectionToken = null
                heartbeatJob = null

                setState(
                    ConnectionState.Error(
                        message = error.message ?: "Heartbeat failed.",
                        canRetry = true
                    )
                )

                false
            }
        }
    }

    private suspend fun markConnectionLost(
        connectionToken: Any,
        message: String
    ) {
        mutex.withLock {
            if (
                isClosed.get() ||
                activeConnectionToken !== connectionToken ||
                _connectionState.value !is ConnectionState.Connected
            ) {
                return@withLock
            }

            cleanupTransport()

            if (
                isClosed.get() ||
                activeConnectionToken !== connectionToken
            ) {
                return@withLock
            }

            activeConnectionToken = null
            heartbeatJob = null

            setState(
                ConnectionState.Error(
                    message = message,
                    canRetry = true
                )
            )
        }
    }

    private fun setState(state: ConnectionState) {
        synchronized(stateLock) {
            _connectionState.value =
                if (isClosed.get()) {
                    ConnectionState.Disconnected
                } else {
                    state
                }
        }
    }

    private suspend fun cleanupTransport() {
        withContext(NonCancellable) {
            try {
                transport.disconnect()

            } catch (error: Exception) {
                Log.e(
                    TAG,
                    "Transport cleanup failed.",
                    error
                )
            }
        }
    }

    fun close() {
        if (!isClosed.compareAndSet(false, true)) {
            return
        }

        val jobToCancel = synchronized(stateLock) {
            activeConnectionToken = null

            val job = heartbeatJob
            heartbeatJob = null

            _connectionState.value = ConnectionState.Disconnected

            job
        }

        jobToCancel?.cancel()

        runCatching {
            transport.close()
        }
    }
}