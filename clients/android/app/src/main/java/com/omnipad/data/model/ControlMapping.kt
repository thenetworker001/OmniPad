package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface ControlMapping {

    @Serializable
    data class ButtonMapping(
        val button: GamepadButton
    ) : ControlMapping

    @Serializable
    data class JoystickMapping(
        val xAxis: GamepadAxis,
        val yAxis: GamepadAxis,
        val clickButton: GamepadButton? = null
    ) : ControlMapping

    @Serializable
    data class TriggerMapping(
        val axis: GamepadAxis
    ) : ControlMapping

    @Serializable
    data class DpadMapping(
        val up: GamepadButton,
        val down: GamepadButton,
        val left: GamepadButton,
        val right: GamepadButton
    ) : ControlMapping
}