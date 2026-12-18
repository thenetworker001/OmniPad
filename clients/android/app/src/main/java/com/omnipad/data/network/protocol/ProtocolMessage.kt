package com.omnipad.data.network.protocol

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
enum class ProtocolMessageType {
    HELLO,
    HELLO_ACK,
    PING,
    PONG,
    GAMEPAD_STATE,
    DISCONNECT
}

@Serializable
data class ProtocolMessage(
    val type: ProtocolMessageType,
    val version: Int = 1,
    val payload: JsonObject? = null
)