package com.omnipad.ui.components.controls

import androidx.compose.ui.graphics.Color
import com.omnipad.data.model.ControlColor

fun ControlColor.toComposeColor(): Color = Color(
    red = red / 255f,
    green = green / 255f,
    blue = blue / 255f,
    alpha = opacity
)