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
) {
    init {
        require(width.isFinite() && width in 0f..1f) {
            "Control width must be between 0 and 1."
        }

        require(height.isFinite() && height in 0f..1f) {
            "Control height must be between 0 and 1."
        }

        require(cornerRadius.isFinite() && cornerRadius in 0f..0.5f) {
            "Corner radius must be between 0 and 0.5."
        }

        require(rotationDegrees.isFinite() && rotationDegrees in 0f..360f) {
            "Rotation must be between 0 and 360 degrees."
        }
    }
}