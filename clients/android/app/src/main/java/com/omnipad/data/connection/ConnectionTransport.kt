package com.omnipad.data.connection

interface ConnectionTransport {

    val type: TransportType
    suspend fun connect(device: ServerDevice)

    suspend fun disconnect()

    suspend fun send(data: ByteArray)

    suspend fun receive(): ByteArray

    fun close()
}