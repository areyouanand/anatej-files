package com.anatej.filemanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp

const val MOTION_ANIMATED = "ANIMATED"
const val MOTION_STATIC = "STATIC"
const val MOTION_OFF = "OFF"

val LocalAnatejPalette = staticCompositionLocalOf { ThemeCatalog.default.palette }
val LocalAnatejSpec = staticCompositionLocalOf { ThemeCatalog.default }
val LocalAnatejAmbientMotion = staticCompositionLocalOf { MOTION_ANIMATED }

// ---------------------------------------------------------------- tokens
// These are the app's chrome colours. Every screen uses them so switching the
// theme recolours the whole UI; file-type colours stay in FileVisuals.

val Ink: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.ink

val Night: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.night

val Surface: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.surface

val SurfaceRaised: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.surfaceRaised

val SurfaceSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.surfaceSoft

val Gold: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.accent

val GoldBright: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.accentBright

val GoldDeep: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.accentDeep

val Mint: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.secondary

val Sky: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.tertiary

val Rose: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.danger

val TextPrimary: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.textMuted

val OutlineSoft: Color
    @Composable @ReadOnlyComposable
    get() = LocalAnatejPalette.current.outline

/** Border weight used by buttons, cards, pills and dialogs for this theme. */
val AnatejBorderWidth: Dp
    @Composable @ReadOnlyComposable
    get() = LocalAnatejSpec.current.shape.border

// ---------------------------------------------------------------- theme

@Composable
fun AnatejTheme(
    themeId: String = ThemeCatalog.default.id,
    accentId: String? = null,
    ambientMotion: String = MOTION_ANIMATED,
    content: @Composable () -> Unit,
) {
    val base = ThemeCatalog.byId(themeId)
    val accent = AccentCatalog.byId(accentId)
    val palette = accent?.applyTo(base.palette) ?: base.palette
    val themed = base.copy(palette = palette)
    CompositionLocalProvider(
        LocalAnatejPalette provides palette,
        LocalAnatejSpec provides themed,
        LocalAnatejAmbientMotion provides ambientMotion,
    ) {
        MaterialTheme(
            colorScheme = schemeFor(palette),
            typography = anatejTypography(base),
            shapes = anatejShapes(themed),
            content = content,
        )
    }
}

private fun schemeFor(p: AnatejPalette) = darkColorScheme(
    primary = p.accent,
    onPrimary = p.onAccent,
    primaryContainer = p.accentDeep,
    onPrimaryContainer = p.accentBright,
    secondary = p.secondary,
    onSecondary = onColorFor(p.secondary),
    secondaryContainer = p.surfaceSoft,
    onSecondaryContainer = p.textPrimary,
    tertiary = p.tertiary,
    onTertiary = onColorFor(p.tertiary),
    tertiaryContainer = p.surfaceSoft,
    onTertiaryContainer = p.textPrimary,
    background = p.ink,
    onBackground = p.textPrimary,
    surface = p.night,
    onSurface = p.textPrimary,
    surfaceVariant = p.surfaceRaised,
    onSurfaceVariant = p.textSecondary,
    outline = p.outline,
    outlineVariant = p.surfaceSoft,
    error = p.danger,
    onError = onColorFor(p.danger),
    errorContainer = p.danger.copy(alpha = 0.22f),
    onErrorContainer = p.textPrimary,
    inverseSurface = p.textPrimary,
    inverseOnSurface = p.ink,
    scrim = Color.Black,
)

private fun onColorFor(color: Color): Color =
    if (color.luminance() > 0.45f) Color(0xFF0A0A0A) else Color(0xFFF7F5EF)
