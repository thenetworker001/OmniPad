package com.omnipad.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ControlMapping {

    @Serializable
    @SerialName("com.omnipad.data.model.ControlMapping.ButtonMapping")
    data class ButtonMapping(
        val button: GamepadButton
    ) : ControlMapping

    @Serializable
    @SerialName("com.omnipad.data.model.ControlMapping.JoystickMapping")
    data class JoystickMapping(
        val xAxis: GamepadAxis,
        val yAxis: GamepadAxis
    ) : ControlMapping

    @Serializable
    @SerialName("com.omnipad.data.model.ControlMapping.TriggerMapping")
    data class TriggerMapping(
        val axis: GamepadAxis
    ) : ControlMapping

    @Serializable
    @SerialName("com.omnipad.data.model.ControlMapping.DpadMapping")
    data class DpadMapping(
        val up: GamepadButton,
        val down: GamepadButton,
        val left: GamepadButton,
        val right: GamepadButton
    ) : ControlMapping
}