package com.shakify.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ShakifyLightColors = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = SecondaryGreen,
    onSecondary = OnPrimary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = SecondaryGreen,
    onTertiary = OnPrimary,
    tertiaryContainer = SecondaryContainer,
    onTertiaryContainer = OnSecondaryContainer,
    background = AppBackground,
    onBackground = TextCharcoal,
    surface = SurfaceWhite,
    onSurface = TextCharcoal,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceTint = PrimaryGreen,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = AppBackground,
    surfaceContainer = SurfaceVariant,
    surfaceContainerHigh = SecondaryContainer,
    surfaceContainerHighest = PrimaryContainer,
    outline = BorderControl,
    outlineVariant = BorderSubtle,
    inverseSurface = TextCharcoal,
    inverseOnSurface = SurfaceWhite,
    inversePrimary = PrimaryContainer,
    error = ErrorForeground,
    onError = SurfaceWhite,
    errorContainer = ErrorBackground,
    onErrorContainer = ErrorForeground,
    scrim = ScrimColor
)

@Composable
fun ShakifyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShakifyLightColors,
        typography = ShakifyTypography,
        shapes = ShakifyShapes,
        content = content
    )
}
