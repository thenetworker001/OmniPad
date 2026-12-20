package com.omnipad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OmniColorScheme = darkColorScheme(

    // Primary
    primary = OmniViolet,
    onPrimary = OmniBackground,
    primaryContainer = OmniVioletContainer,
    onPrimaryContainer = OmniOnVioletContainer,
    inversePrimary = OmniVioletDark,

    // Secondary
    secondary = OmniTextSecondary,
    onSecondary = OmniBackground,
    secondaryContainer = OmniSurfaceElevated,
    onSecondaryContainer = OmniTextPrimary,

    // Tertiary
    tertiary = OmniVioletDark,
    onTertiary = OmniTextPrimary,

    // Background
    background = OmniBackground,
    onBackground = OmniTextPrimary,

    // Surfaces
    surface = OmniSurface,
    onSurface = OmniTextPrimary,

    surfaceVariant = OmniSurfaceVariant,
    onSurfaceVariant = OmniTextSecondary,

    // Borders
    outline = OmniOutline,
    outlineVariant = OmniOutlineVariant,

    // Status
    error = OmniRed,
    onError = OmniBackground,
    errorContainer = OmniErrorContainer,
    onErrorContainer = OmniRed,

    // Inverse
    inverseSurface = OmniTextPrimary,
    inverseOnSurface = OmniBackground,

    // Other
    surfaceTint = OmniViolet,
    scrim = OmniBackground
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