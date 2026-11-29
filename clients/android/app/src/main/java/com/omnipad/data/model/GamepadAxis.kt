package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class GamepadAxis {
    LEFT_STICK_X,
    LEFT_STICK_Y,

    RIGHT_STICK_X,
    RIGHT_STICK_Y,

    LEFT_TRIGGER,
    RIGHT_TRIGGER
}