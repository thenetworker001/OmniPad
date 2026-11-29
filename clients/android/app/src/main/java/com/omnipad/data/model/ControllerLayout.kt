package com.omnipad.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ControllerLayout(
    val id: String,
    val name: String,
    val description: String,
    val isBuiltIn: Boolean = false,
    val controls: List<ControlInstance> = emptyList()
)