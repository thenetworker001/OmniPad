package com.omnipad.data.network

import com.omnipad.data.model.GamepadButton
import com.omnipad.data.model.GamepadState
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object GamepadPacketSerializer {

    private fun Float.finiteOrZero(): Float {
        return if (isFinite()) this else 0f
    }

    fun serialize(state: GamepadState): JsonObject {
        return buildJsonObject {

            put("buttons", buildJsonObject {
                put("a", GamepadButton.A in state.pressedButtons)
                put("b", GamepadButton.B in state.pressedButtons)
                put("x", GamepadButton.X in state.pressedButtons)
                put("y", GamepadButton.Y in state.pressedButtons)

                put("lb", GamepadButton.LEFT_BUMPER in state.pressedButtons)
                put("rb", GamepadButton.RIGHT_BUMPER in state.pressedButtons)

                put("ls", GamepadButton.LEFT_STICK in state.pressedButtons)
                put("rs", GamepadButton.RIGHT_STICK in state.pressedButtons)

                put("start", GamepadButton.START in state.pressedButtons)
                put("select", GamepadButton.BACK in state.pressedButtons)
                put("guide", GamepadButton.GUIDE in state.pressedButtons)
            })

            put("sticks", buildJsonObject {
                put("lx", state.leftStickX.finiteOrZero())
                put("ly", state.leftStickY.finiteOrZero())
                put("rx", state.rightStickX.finiteOrZero())
                put("ry", state.rightStickY.finiteOrZero())
            })

            put("triggers", buildJsonObject {
                put("lt", state.leftTrigger.finiteOrZero())
                put("rt", state.rightTrigger.finiteOrZero())
            })

            put("dpad", buildJsonObject {
                put("x", state.dpadX)
                put("y", state.dpadY)
            })
        }
    }
}