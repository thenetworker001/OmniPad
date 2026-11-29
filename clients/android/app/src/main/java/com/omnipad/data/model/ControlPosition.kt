package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlPosition(
    val centerX: Float,
    val centerY: Float
) {
    init {
        require(centerX in 0f..1f)
        require(centerY in 0f..1f)
    }
}