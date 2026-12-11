package com.anatej.filemanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp

val LocalClayPalette = staticCompositionLocalOf { ClayPalette.Light }
val LocalClaySpec = staticCompositionLocalOf { ClaySpec.Default }

// Compatibility token names used throughout the app. They all resolve to the
// single clay palette; there are no selectable legacy themes.
val Ink: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.background

val Night: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surface

val Surface: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surface

val SurfaceRaised: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surfaceRaised

val SurfaceSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surfaceSoft

val Gold: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accent

val GoldBright: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accentBright

val GoldDeep: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accentDeep

val Mint: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.secondary

val Sky: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.tertiary

val Rose: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.danger

val TextPrimary: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textMuted

val OutlineSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.outline

val AnatejBorderWidth: Dp
    @Composable @ReadOnlyComposable
    get() = LocalClaySpec.current.border

@Composable
fun AnatejClayTheme(
    palette: ClayPalette = ClayPalette.Light,
    spec: ClaySpec = ClaySpec.Default,
    motion: ClayMotion = ClayMotion.Default,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalClayPalette provides palette,
        LocalClaySpec provides spec,
        LocalClayMotion provides motion,
        LocalClayReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = clayColorScheme(palette),
            typography = ClayTypography,
            shapes = ClayShapes,
            content = content,
        )
    }
}

private fun clayColorScheme(p: ClayPalette) = if (p.background.luminance() < 0.5f) darkColorScheme(
    primary = p.accent,
    onPrimary = p.onAccent,
    primaryContainer = p.accentBright,
    onPrimaryContainer = p.textPrimary,
    inversePrimary = p.accentBright,
    secondary = p.secondary,
    onSecondary = p.onAccent,
    secondaryContainer = p.surfaceSoft,
    onSecondaryContainer = p.textPrimary,
    tertiary = p.tertiary,
    onTertiary = p.onAccent,
    tertiaryContainer = p.surfaceSoft,
    onTertiaryContainer = p.textPrimary,
    background = p.background,
    onBackground = p.textPrimary,
    surface = p.surface,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceSoft,
    onSurfaceVariant = p.textSecondary,
    surfaceTint = p.accent,
    inverseSurface = p.textPrimary,
    inverseOnSurface = p.surface,
    error = p.danger,
    onError = p.onAccent,
    errorContainer = p.danger.copy(alpha = 0.14f),
    onErrorContainer = p.danger,
    outline = p.outline,
    outlineVariant = p.outline.copy(alpha = 0.55f),
    scrim = Color.Black,
) else lightColorScheme(
    primary = p.accent,
    onPrimary = p.onAccent,
    primaryContainer = p.accentBright,
    onPrimaryContainer = p.textPrimary,
    inversePrimary = p.accentBright,
    secondary = p.secondary,
    onSecondary = p.onAccent,
    secondaryContainer = p.surfaceSoft,
    onSecondaryContainer = p.textPrimary,
    tertiary = p.tertiary,
    onTertiary = p.onAccent,
    tertiaryContainer = p.surfaceSoft,
    onTertiaryContainer = p.textPrimary,
    background = p.background,
    onBackground = p.textPrimary,
    surface = p.surface,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceSoft,
    onSurfaceVariant = p.textSecondary,
    surfaceTint = p.accent,
    inverseSurface = p.textPrimary,
    inverseOnSurface = p.surface,
    error = p.danger,
    onError = p.onAccent,
    errorContainer = p.danger.copy(alpha = 0.14f),
    onErrorContainer = p.danger,
    outline = p.outline,
    outlineVariant = p.outline.copy(alpha = 0.55f),
    scrim = Color.Black,
)
