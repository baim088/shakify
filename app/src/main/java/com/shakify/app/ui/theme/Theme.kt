package com.shakify.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Light Mode is locked per design_system_shakify.md for high readability in bright environments.
private val ShakifyLightColorScheme = lightColorScheme(
    primary = ShakifyColors.PrimaryStrong,
    onPrimary = ShakifyColors.OnAccent,
    primaryContainer = ShakifyColors.PrimarySoft,
    onPrimaryContainer = ShakifyColors.PrimaryStrong,
    secondary = ShakifyColors.Primary,
    onSecondary = ShakifyColors.OnAccent,
    secondaryContainer = ShakifyColors.PastelPeach,
    onSecondaryContainer = ShakifyColors.TextPrimary,
    tertiary = ShakifyColors.Success,
    onTertiary = ShakifyColors.OnAccent,
    tertiaryContainer = ShakifyColors.SuccessSoft,
    onTertiaryContainer = ShakifyColors.Success,
    background = ShakifyColors.Background,
    onBackground = ShakifyColors.TextPrimary,
    surface = ShakifyColors.Surface,
    onSurface = ShakifyColors.TextPrimary,
    surfaceVariant = ShakifyColors.Background,
    onSurfaceVariant = ShakifyColors.TextSecondary,
    outline = ShakifyColors.Border,
    outlineVariant = ShakifyColors.Border,
    error = ShakifyColors.Error,
    onError = ShakifyColors.OnAccent,
    errorContainer = ShakifyColors.ErrorSoft,
    onErrorContainer = ShakifyColors.Error
)

@Composable
fun ShakifyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShakifyLightColorScheme,
        typography = ShakifyTypography,
        shapes = ShakifyShapes,
        content = content
    )
}
