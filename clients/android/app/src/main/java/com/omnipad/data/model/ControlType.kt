package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ControlType {
    BUTTON,
    DPAD,
    ANALOG_STICK,
    ANALOG_TRIGGER
}