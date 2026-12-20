package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChartFlowDarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Slate950,
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald400,
    secondary = Sky400,
    onSecondary = Slate950,
    secondaryContainer = Sky900,
    onSecondaryContainer = Sky300,
    tertiary = Amber500,
    onTertiary = Slate950,
    tertiaryContainer = Amber900,
    onTertiaryContainer = Amber500,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = Slate900,
    surfaceContainer = Slate800,
    surfaceContainerHigh = Slate750,
    surfaceContainerHighest = Slate700,
    outline = Slate700,
    outlineVariant = Slate600,
    error = Rose500,
    onError = Slate50,
    errorContainer = Rose900,
    onErrorContainer = Rose500
)

val ChartFlowShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ChartFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChartFlowDarkColorScheme,
        typography = AppTypography,
        shapes = ChartFlowShapes,
        content = content
    )
}
