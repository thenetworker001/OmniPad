package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class GamepadButton {
    A,
    B,
    X,
    Y,

    DPAD_UP,
    DPAD_DOWN,
    DPAD_LEFT,
    DPAD_RIGHT,

    LEFT_BUMPER,
    RIGHT_BUMPER,

    LEFT_STICK,
    RIGHT_STICK,

    START,
    BACK,
    GUIDE
}