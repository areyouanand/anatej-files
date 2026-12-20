package com.anatej.filemanager.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class ClayPalette(
    /** Page backdrop behind every clay surface. */
    val background: Color = Color(0xFFEFF2FA),
    /** Default resting surface for content regions. */
    val surface: Color = Color(0xFFF8FAFF),
    /** The top layer of a clay card or floating control. */
    val surfaceRaised: Color = Color(0xFFFFFFFF),
    /** A recessed / secondary surface used for tracks and insets. */
    val surfaceSoft: Color = Color(0xFFE1E6F3),
    /** Primary action and emphasis colour. */
    val accent: Color = Color(0xFF6251C8),
    /** A pale accent used for highlights and gradients. */
    val accentBright: Color = Color(0xFFA99BF5),
    /** A deep accent used for pressed states and accessible accent text. */
    val accentDeep: Color = Color(0xFF4A3AA6),
    /** Supporting mint tone. */
    val secondary: Color = Color(0xFF327767),
    /** Supporting sky tone. */
    val tertiary: Color = Color(0xFF3E72A8),
    /** Destructive action and error colour. */
    val danger: Color = Color(0xFFB23A48),
    val textPrimary: Color = Color(0xFF131B35),
    val textSecondary: Color = Color(0xFF414D69),
    val textMuted: Color = Color(0xFF56627E),
    /** Soft clay seam / border colour. */
    val outline: Color = Color(0xFFC8D0E3),
    /** Text and icons placed on [accent]. */
    val onAccent: Color = Color(0xFFFFFFFF),
    /** A pale violet wash used by ambient backgrounds. */
    val ambient: Color = Color(0xFFE7DEF4),
) {
    /** Highlight-to-shadow accent ramp used by clay buttons and progress bars. */
    val accentGradient: List<Color>
        get() = listOf(accentBright, accent, accentDeep)

    companion object {
        /** Warm light clay used by Light mode and light system themes. */
        val Light: ClayPalette = ClayPalette()

        /** Low-light clay with the same geometry and accessible contrast. */
        val Dark: ClayPalette = ClayPalette(
            background = Color(0xFF0C1120),
            surface = Color(0xFF11192A),
            surfaceRaised = Color(0xFF192338),
            surfaceSoft = Color(0xFF23304A),
            accent = Color(0xFFA99BF5),
            accentBright = Color(0xFFC9BFFF),
            accentDeep = Color(0xFFD8D0FF),
            secondary = Color(0xFF7FD8C0),
            tertiary = Color(0xFF8FC5F5),
            danger = Color(0xFFFF9AA6),
            textPrimary = Color(0xFFF2F6FF),
            textSecondary = Color(0xFFC9D4EE),
            textMuted = Color(0xFFA6B5D2),
            outline = Color(0xFF35435F),
            onAccent = Color(0xFF211A35),
            ambient = Color(0xFF3B2F5C),
        )
    }
}

@Immutable
data class ClaySpec(
    val id: String = "CLAY",
    val name: String = "Atlas",
    val tagline: String = "Ink, paper and color tabs",
    val cornerSmall: Dp = 7.dp,
    val cornerMedium: Dp = 12.dp,
    val cornerLarge: Dp = 19.dp,
    /** Border weight for cards, fields, chips and buttons. */
    val border: Dp = 1.dp,
    /** Depth of the soft dual shadow under raised clay surfaces. */
    val shadow: Dp = 12.dp,
) {
    companion object {
        val Default: ClaySpec = ClaySpec()
    }
}
