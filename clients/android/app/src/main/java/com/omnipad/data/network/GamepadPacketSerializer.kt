package com.omnipad.data.network

import com.omnipad.data.model.GamepadButton
import com.omnipad.data.model.GamepadState
import org.json.JSONObject

object GamepadPacketSerializer {

    // NaN and infinity sanitization/control
    private fun Float.finiteOrZero(): Float {
        return if (isFinite()) this else 0f
    }
    fun serialize(state: GamepadState): String {

        // Button states
        val buttons = JSONObject().apply {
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
        }

        // Analog sticks
        val sticks = JSONObject().apply {
            put("lx", state.leftStickX.finiteOrZero())
            put("ly", state.leftStickY.finiteOrZero())
            put("rx", state.rightStickX.finiteOrZero())
            put("ry", state.rightStickY.finiteOrZero())
        }

        // Triggers
        val triggers = JSONObject().apply {
            put("lt", state.leftTrigger.finiteOrZero())
            put("rt", state.rightTrigger.finiteOrZero())
        }

        // D-pad
        val dpad = JSONObject().apply {
            put("x", state.dpadX)
            put("y", state.dpadY)
        }

        // Complete controller packet
        return JSONObject().apply {
            put("buttons", buttons)
            put("sticks", sticks)
            put("triggers", triggers)
            put("dpad", dpad)
        }.toString()
    }
}