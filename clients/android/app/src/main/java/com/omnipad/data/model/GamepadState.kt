package com.omnipad.data.model

data class GamepadState(
    val pressedButtons: Set<GamepadButton> = emptySet(),

    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,

    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,

    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f
) {
    val dpadX: Int
        get() = when {
            GamepadButton.DPAD_LEFT in pressedButtons &&
                    GamepadButton.DPAD_RIGHT !in pressedButtons -> -1

            GamepadButton.DPAD_RIGHT in pressedButtons &&
                    GamepadButton.DPAD_LEFT !in pressedButtons -> 1

            else -> 0
        }

    val dpadY: Int
        get() = when {
            GamepadButton.DPAD_UP in pressedButtons &&
                    GamepadButton.DPAD_DOWN !in pressedButtons -> -1

            GamepadButton.DPAD_DOWN in pressedButtons &&
                    GamepadButton.DPAD_UP !in pressedButtons -> 1

            else -> 0
        }
}