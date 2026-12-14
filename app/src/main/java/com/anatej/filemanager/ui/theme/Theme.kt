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
// single clay palette; there are no selectable legacy themes. Prefer
// LocalClayPalette.current / LocalClaySpec.current in new code.
@Deprecated("Legacy token alias. Use LocalClayPalette.current.background instead.", ReplaceWith("LocalClayPalette.current.background"))
val Ink: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.background

@Deprecated("Legacy token alias. Use LocalClayPalette.current.surface instead.", ReplaceWith("LocalClayPalette.current.surface"))
val Night: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surface

@Deprecated("Legacy token alias. Use LocalClayPalette.current.surface instead.", ReplaceWith("LocalClayPalette.current.surface"))
val Surface: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surface

@Deprecated("Legacy token alias. Use LocalClayPalette.current.surfaceRaised instead.", ReplaceWith("LocalClayPalette.current.surfaceRaised"))
val SurfaceRaised: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surfaceRaised

@Deprecated("Legacy token alias. Use LocalClayPalette.current.surfaceSoft instead.", ReplaceWith("LocalClayPalette.current.surfaceSoft"))
val SurfaceSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.surfaceSoft

@Deprecated("Legacy token alias. Use LocalClayPalette.current.accent instead.", ReplaceWith("LocalClayPalette.current.accent"))
val Gold: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accent

@Deprecated("Legacy token alias. Use LocalClayPalette.current.accentBright instead.", ReplaceWith("LocalClayPalette.current.accentBright"))
val GoldBright: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accentBright

@Deprecated("Legacy token alias. Use LocalClayPalette.current.accentDeep instead.", ReplaceWith("LocalClayPalette.current.accentDeep"))
val GoldDeep: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.accentDeep

@Deprecated("Legacy token alias. Use LocalClayPalette.current.secondary instead.", ReplaceWith("LocalClayPalette.current.secondary"))
val Mint: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.secondary

@Deprecated("Legacy token alias. Use LocalClayPalette.current.tertiary instead.", ReplaceWith("LocalClayPalette.current.tertiary"))
val Sky: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.tertiary

@Deprecated("Legacy token alias. Use LocalClayPalette.current.danger instead.", ReplaceWith("LocalClayPalette.current.danger"))
val Rose: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.danger

@Deprecated("Legacy token alias. Use LocalClayPalette.current.textPrimary instead.", ReplaceWith("LocalClayPalette.current.textPrimary"))
val TextPrimary: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textPrimary

@Deprecated("Legacy token alias. Use LocalClayPalette.current.textSecondary instead.", ReplaceWith("LocalClayPalette.current.textSecondary"))
val TextSecondary: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textSecondary

@Deprecated("Legacy token alias. Use LocalClayPalette.current.textMuted instead.", ReplaceWith("LocalClayPalette.current.textMuted"))
val TextMuted: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.textMuted

@Deprecated("Legacy token alias. Use LocalClayPalette.current.outline instead.", ReplaceWith("LocalClayPalette.current.outline"))
val OutlineSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalClayPalette.current.outline

@Deprecated("Legacy token alias. Use LocalClaySpec.current.border instead.", ReplaceWith("LocalClaySpec.current.border"))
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
    surfaceDim = p.background,
    surfaceBright = p.surfaceSoft,
    surfaceContainerLowest = p.background,
    surfaceContainerLow = p.surface,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surfaceRaised,
    surfaceContainerHighest = p.surfaceSoft,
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
    surfaceDim = p.surfaceSoft,
    surfaceBright = p.surfaceRaised,
    surfaceContainerLowest = p.surfaceRaised,
    surfaceContainerLow = p.surface,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surfaceRaised,
    surfaceContainerHighest = p.surfaceSoft,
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
