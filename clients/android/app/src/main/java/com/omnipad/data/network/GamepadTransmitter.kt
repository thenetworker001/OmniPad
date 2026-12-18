package com.omnipad.data.network

import android.util.Log
import com.omnipad.data.connection.ConnectionManager
import com.omnipad.data.input.InputManager
import com.omnipad.data.network.protocol.ProtocolMessage
import com.omnipad.data.network.protocol.ProtocolMessageType
import com.omnipad.data.network.protocol.ProtocolSerializer
import kotlinx.coroutines.CancellationException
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
            sendFinalNeutralState()
        }
    }

    /**
     * Resets all local inputs and attempts to send a neutral gamepad state.
     *
     * NonCancellable ensures that coroutine cancellation does not interrupt
     * this cleanup attempt.
     *
     * A successful UDP send does not guarantee server-side delivery.
     * The server's packet timeout remains the fallback mechanism.
     */
    private suspend fun sendFinalNeutralState() {
        withContext(NonCancellable) {
            inputManager.reset()

            try {
                val neutralPacket = serializeGamepadState()

                connectionManager.send(neutralPacket)

                Log.d(TAG, "Final neutral-state packet sent.")

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                Log.w(
                    TAG,
                    "Failed to send final neutral-state packet.",
                    error
                )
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

    private companion object {
        const val TAG = "OmniPadTransmitter"
    }
}