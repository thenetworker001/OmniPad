package com.omnipad.data.connection

sealed interface ConnectionState {

    data object Disconnected : ConnectionState

    data class Connecting(
        val deviceId: String
    ) : ConnectionState

    data class Connected(
        val connection: ActiveConnection
    ) : ConnectionState

    data class Reconnecting(
        val connection: ActiveConnection,
        val attempt: Int
    ) : ConnectionState

    data class Disconnecting(
        val connection: ActiveConnection
    ) : ConnectionState

    data class Error(
        val message: String,
        val canRetry: Boolean
    ) : ConnectionState
}

data class ActiveConnection(
    val deviceId: String,
    val deviceName: String,
    val transportType: TransportType
)

enum class TransportType {
    WIFI,
    USB,
    BLUETOOTH
}