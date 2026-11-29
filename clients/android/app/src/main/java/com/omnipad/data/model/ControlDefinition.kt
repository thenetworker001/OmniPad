package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlDefinition(
    val id: String,
    val type: ControlType,
    val mapping: ControlMapping
)