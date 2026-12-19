package com.omnipad.data.network.protocol

import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

object ProtocolSerializer {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun serialize(message: ProtocolMessage): ByteArray {
        return json.encodeToString(message)
            .toByteArray(Charsets.UTF_8)
    }

    fun deserialize(data: ByteArray): ProtocolMessage {
        return json.decodeFromString(
            data.decodeToString(throwOnInvalidSequence = true)
        )
    }
}