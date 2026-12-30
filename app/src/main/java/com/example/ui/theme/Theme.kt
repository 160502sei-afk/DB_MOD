package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalDamaiPalette = staticCompositionLocalOf { EmeraldPalette }

private fun buildColorScheme(palette: DamaiPalette) = darkColorScheme(
    primary = palette.accentPrimary,
    onPrimary = palette.textPrimary,
    primaryContainer = palette.panelElevated,
    onPrimaryContainer = palette.textPrimary,
    secondary = palette.accentSecondary,
    onSecondary = palette.bgVoid,
    secondaryContainer = palette.panel,
    onSecondaryContainer = palette.textSecondary,
    tertiary = palette.accentTertiary,
    onTertiary = palette.bgVoid,
    tertiaryContainer = palette.panel,
    onTertiaryContainer = palette.accentTertiary,
    background = palette.bgVoid,
    onBackground = palette.textPrimary,
    surface = palette.bgDeep,
    onSurface = palette.textPrimary,
    surfaceVariant = palette.panel,
    onSurfaceVariant = palette.textMuted,
    surfaceContainerLowest = palette.bgVoid,
    surfaceContainerLow = palette.bgDeep,
    surfaceContainer = palette.panel,
    surfaceContainerHigh = palette.panelElevated,
    surfaceContainerHighest = palette.border,
    outline = palette.border,
    outlineVariant = palette.border.copy(alpha = 0.55f),
    error = palette.negative,
    onError = palette.textPrimary,
    errorContainer = palette.negativeContainer,
    onErrorContainer = palette.negative,
)

private val DamaiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun DamaiPksTheme(
    themeId: DamaiThemeId = DamaiThemeId.EMERALD,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(themeId)
    CompositionLocalProvider(LocalDamaiPalette provides palette) {
        MaterialTheme(
            colorScheme = buildColorScheme(palette),
            typography = DamaiTypography,
            shapes = DamaiShapes,
            content = content,
        )
    }
}
