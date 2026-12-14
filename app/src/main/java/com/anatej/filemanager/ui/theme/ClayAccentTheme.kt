package com.anatej.filemanager.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.core.ClayAccent
import com.anatej.filemanager.core.ShadowDepth
import com.anatej.filemanager.core.ThemeMode

data class ClayAccentColors(
    val accent: Color,
    val accentBright: Color,
    val accentDeep: Color,
    val onAccent: Color,
)

private val LIGHT_ACCENTS = mapOf(
    ClayAccent.LAVENDER to ClayAccentColors(Color(0xFF6251C8), Color(0xFFA99BF5), Color(0xFF4A3AA6), Color.White),
    ClayAccent.MINT to ClayAccentColors(Color(0xFF196B5A), Color(0xFF7FD8C0), Color(0xFF125143), Color.White),
    ClayAccent.SKY to ClayAccentColors(Color(0xFF2166A3), Color(0xFF7FC0F5), Color(0xFF174E7F), Color.White),
    ClayAccent.ROSE to ClayAccentColors(Color(0xFFB03A58), Color(0xFFF4A3B5), Color(0xFF8C2842), Color.White),
    ClayAccent.AMBER to ClayAccentColors(Color(0xFF8A5A12), Color(0xFFF0C36B), Color(0xFF6A430A), Color.White),
    ClayAccent.OCEAN to ClayAccentColors(Color(0xFF176277), Color(0xFF7BD3E6), Color(0xFF104A5B), Color.White),
)

private val DARK_ACCENTS = mapOf(
    ClayAccent.LAVENDER to ClayAccentColors(Color(0xFFA99BF5), Color(0xFFC9BFFF), Color(0xFFD8D0FF), Color(0xFF211A35)),
    ClayAccent.MINT to ClayAccentColors(Color(0xFF7FD8C0), Color(0xFFB5F0DF), Color(0xFFD6F8EE), Color(0xFF10261F)),
    ClayAccent.SKY to ClayAccentColors(Color(0xFF8FC5F5), Color(0xFFC1E2FC), Color(0xFFDCEFFF), Color(0xFF102030)),
    ClayAccent.ROSE to ClayAccentColors(Color(0xFFFF9FB2), Color(0xFFFFD0D9), Color(0xFFFFE6EB), Color(0xFF351018)),
    ClayAccent.AMBER to ClayAccentColors(Color(0xFFF0C36B), Color(0xFFFFE0A8), Color(0xFFFFF0D6), Color(0xFF2E2105)),
    ClayAccent.OCEAN to ClayAccentColors(Color(0xFF7BD3E6), Color(0xFFB8EEF7), Color(0xFFD7F7FD), Color(0xFF0D252C)),
)

fun clayAccentColors(accent: ClayAccent, dark: Boolean): ClayAccentColors =
    (if (dark) DARK_ACCENTS else LIGHT_ACCENTS).getValue(accent)

/** Applies an accent family while keeping all clay surfaces and typography. */
fun ClayPalette.withAccent(accent: ClayAccent, dark: Boolean): ClayPalette {
    val colors = clayAccentColors(accent, dark)
    return copy(
        accent = colors.accent,
        accentBright = colors.accentBright,
        accentDeep = colors.accentDeep,
        onAccent = colors.onAccent,
    )
}

/** True when the minute of day falls inside the configured overnight window. */
fun isScheduledNight(minuteOfDay: Int, startHour: Int, endHour: Int): Boolean {
    val minute = minuteOfDay.coerceIn(0, 24 * 60 - 1)
    val start = startHour.coerceIn(0, 23) * 60
    val end = endHour.coerceIn(0, 23) * 60
    if (start == end) return false
    return if (start < end) minute in start until end else minute >= start || minute < end
}

fun resolveDarkTheme(
    mode: ThemeMode,
    systemDark: Boolean,
    scheduleStartHour: Int,
    scheduleEndHour: Int,
    minuteOfDay: Int,
): Boolean = when (mode) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SCHEDULE -> isScheduledNight(minuteOfDay, scheduleStartHour, scheduleEndHour)
}

fun highContrastPalette(palette: ClayPalette): ClayPalette {
    val dark = palette.background.luminance() < 0.5f
    return if (dark) {
        palette.copy(
            background = Color(0xFF000000),
            surface = Color(0xFF0D0D12),
            surfaceRaised = Color(0xFF17171F),
            surfaceSoft = Color(0xFF262631),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFE8E8F2),
            textMuted = Color(0xFFC8C8D8),
            outline = Color(0xFF8A8AA0),
        )
    } else {
        palette.copy(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFFFFFFF),
            surfaceRaised = Color(0xFFFFFFFF),
            surfaceSoft = Color(0xFFE3E3EA),
            textPrimary = Color(0xFF111114),
            textSecondary = Color(0xFF33333C),
            textMuted = Color(0xFF4A4A56),
            outline = Color(0xFF6E6E80),
        )
    }
}

fun amoledPalette(palette: ClayPalette): ClayPalette = palette.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF08080C),
    surfaceRaised = Color(0xFF101016),
    surfaceSoft = Color(0xFF1C1C25),
    outline = Color(0xFF3A3A4A),
)

fun claySpecFor(shadowDepth: ShadowDepth, highContrast: Boolean = false): ClaySpec {
    val depth = when (shadowDepth) {
        ShadowDepth.FLAT -> 0.dp
        ShadowDepth.SOFT -> 6.dp
        ShadowDepth.BALANCED -> 12.dp
        ShadowDepth.DEEP -> 20.dp
    }
    return ClaySpec.Default.copy(shadow = depth, border = if (highContrast) 1.5.dp else 1.dp)
}

/**
 * Material You accents are mapped onto clay surfaces. The seed is nudged toward
 * black or white until primary text on it and accent text on every surface meet
 * 4.5:1, so dynamic colour never breaks contrast.
 */
fun dynamicAccentPalette(palette: ClayPalette, seed: Color): ClayPalette {
    val dark = palette.background.luminance() < 0.5f
    val surfaces = listOf(palette.background, palette.surface, palette.surfaceRaised, palette.surfaceSoft)
    val target = if (dark) Color.White else Color.Black
    var accent = seed
    var guard = 0
    while (guard++ < 24 && (surfaces.any { contrast(accent, it) < 4.5f } || onAccentFor(accent) == null)) {
        accent = lerp(accent, target, 0.06f)
    }
    val onAccent = onAccentFor(accent) ?: if (dark) Color(0xFF17121F) else Color.White
    val bright = lerp(accent, Color.White, if (dark) 0.30f else 0.45f)
    val deep = lerp(accent, if (dark) Color.White else Color.Black, if (dark) 0.65f else 0.35f)
    return palette.copy(
        accent = accent,
        accentBright = bright,
        accentDeep = deep,
        onAccent = onAccent,
    )
}

private fun onAccentFor(accent: Color): Color? = when {
    contrast(Color.White, accent) >= 4.5f -> Color.White
    contrast(Color(0xFF17121F), accent) >= 4.5f -> Color(0xFF17121F)
    else -> null
}

fun contrast(a: Color, b: Color): Float {
    val first = a.luminance()
    val second = b.luminance()
    return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

fun ensureAccentContrast(palette: ClayPalette): ClayPalette {
    val dark = palette.background.luminance() < 0.5f
    val surfaces = listOf(palette.background, palette.surface, palette.surfaceRaised, palette.surfaceSoft)
    val target = if (dark) Color.White else Color.Black
    var accent = palette.accent
    var guard = 0
    while (guard++ < 24 && (surfaces.any { contrast(accent, it) < 4.5f } || onAccentFor(accent) == null)) {
        accent = lerp(accent, target, 0.06f)
    }
    if (accent == palette.accent && onAccentFor(accent) != null) return palette
    return palette.copy(
        accent = accent,
        onAccent = onAccentFor(accent) ?: palette.onAccent,
        accentDeep = lerp(accent, if (dark) Color.White else Color.Black, if (dark) 0.65f else 0.35f),
        accentBright = lerp(accent, Color.White, if (dark) 0.30f else 0.45f),
    )
}

fun resolveClayPalette(
    dark: Boolean,
    accent: ClayAccent,
    dynamicSeed: Color?,
    highContrast: Boolean,
    amoled: Boolean,
): ClayPalette {
    var palette = if (dark) ClayPalette.Dark else ClayPalette.Light
    if (dark && amoled) palette = amoledPalette(palette)
    if (highContrast) palette = highContrastPalette(palette)
    palette = ensureAccentContrast(palette.withAccent(accent, dark))
    if (dynamicSeed != null) palette = dynamicAccentPalette(palette, dynamicSeed)
    return palette
}
