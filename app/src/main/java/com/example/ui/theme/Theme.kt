package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixSurfaceHigh = androidx.compose.ui.graphics.Color(0xFFEAF0F7)

private val NearHelpLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = PureWhite,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = BrandBlueDark,
    secondary = BrandEmerald,
    onSecondary = PureWhite,
    secondaryContainer = BrandEmeraldSoft,
    onSecondaryContainer = BrandEmerald,
    tertiary = StarAmber,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftSurface,
    surfaceContainer = SubtleSurface,
    surfaceContainerHigh = ColorMixSurfaceHigh,
    surfaceContainerHighest = CardOutline,
    outline = CardOutline,
    outlineVariant = CardOutlineStrong,
    error = StatusError,
    onError = PureWhite,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

val NearHelpShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NearHelpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NearHelpLightColorScheme,
        typography = Typography,
        shapes = NearHelpShapes,
        content = content
    )
}
