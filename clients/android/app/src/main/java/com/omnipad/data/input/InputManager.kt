package com.omnipad.data.input

import com.omnipad.data.model.GamepadAxis
import com.omnipad.data.model.GamepadButton
import com.omnipad.data.model.GamepadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class InputManager {

    private val _state = MutableStateFlow(GamepadState())

    val state: StateFlow<GamepadState> = _state

    // Button input

    fun pressButton(button: GamepadButton) {
        _state.value = _state.value.copy(
            pressedButtons = _state.value.pressedButtons + button
        )
    }

    fun releaseButton(button: GamepadButton) {
        _state.value = _state.value.copy(
            pressedButtons = _state.value.pressedButtons - button
        )
    }

    // Analog input

    fun updateAxis(axis: GamepadAxis, value: Float) {

        // NaN and infinity value sanitization/control
        if (!value.isFinite()) return

        _state.value = when (axis) {

            GamepadAxis.LEFT_STICK_X ->
                _state.value.copy(leftStickX = value.coerceIn(-1f, 1f))

            GamepadAxis.LEFT_STICK_Y ->
                _state.value.copy(leftStickY = value.coerceIn(-1f, 1f))

            GamepadAxis.RIGHT_STICK_X ->
                _state.value.copy(rightStickX = value.coerceIn(-1f, 1f))

            GamepadAxis.RIGHT_STICK_Y ->
                _state.value.copy(rightStickY = value.coerceIn(-1f, 1f))

            GamepadAxis.LEFT_TRIGGER ->
                _state.value.copy(leftTrigger = value.coerceIn(0f, 1f))

            GamepadAxis.RIGHT_TRIGGER ->
                _state.value.copy(rightTrigger = value.coerceIn(0f, 1f))
        }
    }

    // Reset all inputs

    fun reset() {
        _state.value = GamepadState()
    }
}