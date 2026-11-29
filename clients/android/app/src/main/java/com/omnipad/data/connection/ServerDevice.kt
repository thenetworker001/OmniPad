package com.omnipad.data.connection

data class ServerDevice(
    val id: String,
    val name: String,
    val supportedTransports: Set<TransportType>,
    val wifiAddress: WifiAddress? = null
)

data class WifiAddress(
    val host: String,
    val port: Int = 5005
)