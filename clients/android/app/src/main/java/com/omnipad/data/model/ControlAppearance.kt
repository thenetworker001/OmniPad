package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlAppearance(
    val shape: ControlShape,
    val color: ControlColor,
    val width: Float,
    val height: Float,
    val cornerRadius: Float = 0f,
    val rotationDegrees: Float = 0f
)