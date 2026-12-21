package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BillCollectLightScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = CrispWhite,
    primaryContainer = SkyContainer,
    onPrimaryContainer = NavyDeep,
    secondary = SkyAccent,
    onSecondary = CrispWhite,
    secondaryContainer = SkyLight,
    onSecondaryContainer = NavyPrimary,
    tertiary = RoyalBlue,
    onTertiary = CrispWhite,
    background = IceSurface,
    onBackground = TextPrimary,
    surface = CrispWhite,
    onSurface = TextPrimary,
    surfaceVariant = IceSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = ColorTokens.SubtleDivider,
    error = StatusDanger,
    onError = CrispWhite,
    errorContainer = StatusDangerBg,
    onErrorContainer = StatusDanger
)

private val BillCollectDarkScheme = darkColorScheme(
    primary = SkyAccent,
    onPrimary = NavyDeep,
    primaryContainer = DarkContainer,
    onPrimaryContainer = DarkOnSurface,
    secondary = SkyContainer,
    onSecondary = NavyDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = RoyalBlue,
    onTertiary = CrispWhite,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceVariant,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = StatusDanger,
    onError = CrispWhite
)

private object ColorTokens {
    val SubtleDivider = SlateBorder.copy(alpha = 0.7f)
}

val BillCollectShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BillCollectTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BillCollectDarkScheme else BillCollectLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BillCollectTypography,
        shapes = BillCollectShapes,
        content = content
    )
}
