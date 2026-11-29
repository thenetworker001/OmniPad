package com.omnipad.data.network

import com.omnipad.data.connection.ConnectionManager
import com.omnipad.data.input.InputManager
import com.omnipad.data.network.protocol.ProtocolMessage
import com.omnipad.data.network.protocol.ProtocolMessageType
import com.omnipad.data.network.protocol.ProtocolSerializer
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

class GamepadTransmitter(
    private val inputManager: InputManager,
    private val connectionManager: ConnectionManager
) {

    suspend fun transmit() {
        try {
            while (currentCoroutineContext().isActive) {

                val packet = serializeGamepadState()

                connectionManager.send(packet)

                delay(20) // 50 Hz
            }

        } finally {
            withContext(NonCancellable) {

                inputManager.reset()

                runCatching {
                    connectionManager.send(
                        serializeGamepadState()
                    )
                }
            }
        }
    }

    private fun serializeGamepadState(): ByteArray {

        val stateJson = GamepadPacketSerializer.serialize(
            inputManager.state.value
        )

        val payload = Json.parseToJsonElement(stateJson).jsonObject

        val message = ProtocolMessage(
            type = ProtocolMessageType.GAMEPAD_STATE,
            payload = payload
        )

        return ProtocolSerializer.serialize(message)
    }
}