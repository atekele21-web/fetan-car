package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FetanLightColorScheme = lightColorScheme(
    primary = CobaltBlue,
    onPrimary = StudioWhite,
    primaryContainer = CobaltBlueContainer,
    onPrimaryContainer = CobaltBlueDark,
    secondary = SunOrange,
    onSecondary = StudioWhite,
    secondaryContainer = SunOrangeSoft,
    onSecondaryContainer = SunOrangeDark,
    tertiary = CobaltBlueDark,
    onTertiary = StudioWhite,
    background = StudioCanvas,
    onBackground = InkPrimary,
    surface = StudioWhite,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = StudioOutline,
    outlineVariant = StudioOutlineStrong,
    error = StatusRejectedInk,
    onError = StudioWhite,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusRejectedInk,
)

val FetanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FetanCarEqubTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FetanLightColorScheme,
        typography = FetanTypography,
        shapes = FetanShapes,
        content = content,
    )
}
