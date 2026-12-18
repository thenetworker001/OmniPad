package com.omnipad.data.connection.transport

import com.omnipad.data.connection.ConnectionTransport
import com.omnipad.data.connection.ServerDevice
import com.omnipad.data.network.UdpClient
import com.omnipad.data.connection.TransportType

class WifiTransport(
    private val udpClient: UdpClient = UdpClient()
) : ConnectionTransport {

    override val type = TransportType.WIFI

    override suspend fun connect(device: ServerDevice) {
        val address = requireNotNull(device.wifiAddress) {
            "This device has no Wi-Fi address."
        }

        udpClient.connect(
            host = address.host,
            port = address.port
        )
    }

    override suspend fun disconnect() {
        udpClient.disconnect()
    }

    override suspend fun send(data: ByteArray) {
        udpClient.send(data)
    }

    override suspend fun receive(): ByteArray {
        return udpClient.receive()
    }

    override fun close() {
        udpClient.close()
    }
}