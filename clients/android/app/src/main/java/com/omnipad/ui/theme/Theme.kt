package com.omnipad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OmniColorScheme = darkColorScheme(

    primary = OmniCyan,
    onPrimary = OmniBackground,

    secondary = OmniCyanDark,
    onSecondary = OmniTextPrimary,

    background = OmniBackground,
    onBackground = OmniTextPrimary,

    surface = OmniSurface,
    onSurface = OmniTextPrimary,

    surfaceVariant = OmniSurfaceVariant,
    onSurfaceVariant = OmniTextSecondary,

    error = OmniRed
)

@Composable
fun OmniPadTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OmniColorScheme,
        typography = Typography,
        content = content
    )
}