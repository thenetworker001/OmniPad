package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlInstance(
    val definition: ControlDefinition,
    val appearance: ControlAppearance,
    val position: ControlPosition
)