package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlColor(
    val red: Int,
    val green: Int,
    val blue: Int,
    val opacity: Float = 1f
) {
    init {
        require(red in 0..255)
        require(green in 0..255)
        require(blue in 0..255)
        require(opacity in 0f..1f)
    }
}