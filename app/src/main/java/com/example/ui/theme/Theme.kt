package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusLightColorScheme = lightColorScheme(
    primary = CampusDeepGreen,
    onPrimary = CampusWhite,
    primaryContainer = CampusLimeSoft,
    onPrimaryContainer = CampusDeepGreen,
    secondary = CampusLime,
    onSecondary = CampusDeepGreen,
    secondaryContainer = CampusLimeSoft,
    onSecondaryContainer = CampusDeepGreen,
    tertiary = CampusBarMuted,
    onTertiary = CampusWhite,
    background = CampusBackground,
    onBackground = CampusDeepGreen,
    surface = CampusSurface,
    onSurface = CampusDeepGreen,
    surfaceVariant = CampusSurfaceMuted,
    onSurfaceVariant = CampusGreenMuted,
    outline = CampusBorderStrong,
    outlineVariant = CampusBorder,
    error = CampusError,
    onError = CampusWhite,
    errorContainer = CampusErrorContainer,
    onErrorContainer = CampusError,
)

private val CampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CampusLightColorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content,
    )
}
