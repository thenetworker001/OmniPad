package com.omnipad.data.connection

import com.omnipad.data.network.protocol.ProtocolMessage
import com.omnipad.data.network.protocol.ProtocolMessageType
import com.omnipad.data.network.protocol.ProtocolSerializer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.net.SocketTimeoutException
import kotlinx.coroutines.flow.asStateFlow

class ConnectionManager(
    private val transport: ConnectionTransport,
    private val scope: CoroutineScope
) {

    private val mutex = Mutex()

    private var heartbeatJob: Job? = null
    @Volatile
    private var isClosed = false

    private val _connectionState =
        kotlinx.coroutines.flow.MutableStateFlow<ConnectionState>(
            ConnectionState.Disconnected
        )

    val connectionState = _connectionState.asStateFlow()

    companion object {
        private const val HEARTBEAT_INTERVAL_MS = 2_000L
        private const val HEARTBEAT_TIMEOUT_MS = 6_000L
        private const val RECEIVE_RETRY_DELAY_MS = 50L
    }

    suspend fun connect(device: ServerDevice) = mutex.withLock {

        check(!isClosed) {
            "Connection manager has been closed."
        }

        check(_connectionState.value !is ConnectionState.Connected) {
            "Already connected."
        }

        check(_connectionState.value !is ConnectionState.Connecting) {
            "Connection attempt already in progress."
        }

        _connectionState.value =
            ConnectionState.Connecting(device.id)

        try {
            require(TransportType.WIFI in device.supportedTransports) {
                "Wi-Fi is not supported by this device."
            }

            transport.connect(device)

            val hello = ProtocolSerializer.serialize(
                ProtocolMessage(
                    type = ProtocolMessageType.HELLO
                )
            )

            var response: ProtocolMessage? = null

            for (attempt in 1..3) {
                transport.send(hello)

                try {
                    response = ProtocolSerializer.deserialize(
                        transport.receive()
                    )
                    break
                } catch (error: SocketTimeoutException) {
                    if (attempt == 3) throw error
                }
            }

            require(response?.type == ProtocolMessageType.HELLO_ACK) {
                "Invalid response from server."
            }

            require(response.version == 1) {
                "Unsupported protocol version."
            }

            _connectionState.value =
                ConnectionState.Connected(
                    ActiveConnection(
                        deviceId = device.id,
                        deviceName = device.name,
                        transportType = TransportType.WIFI
                    )
                )

            heartbeatJob = scope.launch {
                monitorConnection()
            }

            if (isClosed) {
                heartbeatJob?.cancel()
                heartbeatJob = null
                cleanupTransport()
                _connectionState.value = ConnectionState.Disconnected
            }

        } catch (error: CancellationException) {

            cleanupTransport()

            _connectionState.value =
                ConnectionState.Disconnected

            throw error

        } catch (error: Exception) {

            cleanupTransport()

            if (isClosed) {
                _connectionState.value = ConnectionState.Disconnected
            } else {
                _connectionState.value =
                    ConnectionState.Error(
                        message = error.message ?: "Connection failed.",
                        canRetry = true
                    )
            }
        }
    }

    suspend fun disconnect() {

        heartbeatJob?.cancelAndJoin()
        heartbeatJob = null

        mutex.withLock {

            if (_connectionState.value is ConnectionState.Disconnected) {
                return@withLock
            }

            val activeConnection =
                (_connectionState.value as? ConnectionState.Connected)
                    ?.connection

            if (activeConnection != null) {
                _connectionState.value =
                    ConnectionState.Disconnecting(activeConnection)
            }

            try {
                transport.disconnect()

                _connectionState.value =
                    ConnectionState.Disconnected

            } catch (error: CancellationException) {

                cleanupTransport()

                _connectionState.value =
                    ConnectionState.Disconnected

                throw error

            } catch (error: Exception) {

                _connectionState.value =
                    ConnectionState.Error(
                        message = error.message ?: "Disconnection failed.",
                        canRetry = true
                    )
            }
        }
    }

    suspend fun send(data: ByteArray) = mutex.withLock {

        check(_connectionState.value is ConnectionState.Connected) {
            "Cannot send data: not connected."
        }

        try {
            transport.send(data)

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {

            heartbeatJob?.cancel()

            cleanupTransport()

            if (isClosed) {
                _connectionState.value = ConnectionState.Disconnected
            } else {
                _connectionState.value =
                    ConnectionState.Error(
                        message = error.message ?: "Data transmission failed.",
                        canRetry = true
                    )
            }

            throw error
        }
    }

    private suspend fun monitorConnection() {

        var lastPingAt = 0L
        var lastPongAt = System.nanoTime()

        val heartbeatIntervalNanos =
            HEARTBEAT_INTERVAL_MS * 1_000_000L

        val heartbeatTimeoutNanos =
            HEARTBEAT_TIMEOUT_MS * 1_000_000L

        while (currentCoroutineContext().isActive) {

            val now = System.nanoTime()

            // Send a PING periodically.
            if (now - lastPingAt >= heartbeatIntervalNanos) {

                if (!sendHeartbeatPing()) {
                    return
                }

                lastPingAt = System.nanoTime()
            }

            // Wait for incoming messages.
            try {
                val data = transport.receive()

                val message = try {
                    ProtocolSerializer.deserialize(data)
                } catch (error: Exception) {
                    // Ignore malformed or unrecognized packets.
                    delay(RECEIVE_RETRY_DELAY_MS)
                    continue
                }

                if (
                    message.type == ProtocolMessageType.PONG &&
                    message.version == 1
                ) {
                    lastPongAt = System.nanoTime()
                }

            } catch (error: SocketTimeoutException) {
                // No packet arrived during this receive attempt.

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                markConnectionLost(
                    error.message ?: "Connection to server was lost."
                )
                return
            }

            // Check whether the server has stopped responding.
            if (System.nanoTime() - lastPongAt >= heartbeatTimeoutNanos) {

                markConnectionLost(
                    "Server stopped responding."
                )

                return
            }
        }
    }

    private suspend fun sendHeartbeatPing(): Boolean {

        val ping = ProtocolSerializer.serialize(
            ProtocolMessage(
                type = ProtocolMessageType.PING
            )
        )

        return mutex.withLock {

            if (_connectionState.value !is ConnectionState.Connected) {
                return@withLock false
            }

            try {
                transport.send(ping)
                true

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {

                if (_connectionState.value !is ConnectionState.Connected) {
                    return@withLock false
                }

                cleanupTransport()

                if (_connectionState.value is ConnectionState.Connected) {
                    _connectionState.value =
                        ConnectionState.Error(
                            message = error.message ?: "Heartbeat failed.",
                            canRetry = true
                        )
                }

                false
            }
        }
    }

    private suspend fun markConnectionLost(message: String) {

        mutex.withLock {

            if (_connectionState.value !is ConnectionState.Connected) {
                return@withLock
            }

            cleanupTransport()

            _connectionState.value =
                ConnectionState.Error(
                    message = message,
                    canRetry = true
                )
        }
    }

    private suspend fun cleanupTransport() {
        withContext(NonCancellable) {
            runCatching {
                transport.disconnect()
            }
        }
    }

    fun close() {
        isClosed = true

        heartbeatJob?.cancel()
        heartbeatJob = null

        _connectionState.value = ConnectionState.Disconnected

        transport.close()
    }
}