package com.anatej.filemanager.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The clay design language's complete colour set. Light and dark values are
 * chosen for warm pastel surfaces and checked for readable text contrast:
 *
 * - [textPrimary] on [surface] is ~14.5:1
 * - [textSecondary] on [surface] is ~7.0:1
 * - [textMuted] on every surface is >= 4.9:1
 * - [accent], [secondary], [tertiary] and [danger] on every surface are >= 4.5:1
 * - [onAccent] on [accent] is ~5.9:1 and on [danger] is ~5.8:1
 *
 * Decorative colours ([accentBright], [outline]) are intentionally not used
 * for essential small text.
 */
@Immutable
data class ClayPalette(
    /** Page backdrop behind every clay surface. */
    val background: Color = Color(0xFFF2ECE6),
    /** Default resting surface for content regions. */
    val surface: Color = Color(0xFFFFF9F4),
    /** The top layer of a clay card or floating control. */
    val surfaceRaised: Color = Color(0xFFFFFDFB),
    /** A recessed / secondary surface used for tracks and insets. */
    val surfaceSoft: Color = Color(0xFFE9E1DA),
    /** Primary action and emphasis colour. */
    val accent: Color = Color(0xFF6251C8),
    /** A pale accent used for highlights and gradients. */
    val accentBright: Color = Color(0xFFA99BF5),
    /** A deep accent used for pressed states and accessible accent text. */
    val accentDeep: Color = Color(0xFF4A3AA6),
    /** Supporting mint tone. */
    val secondary: Color = Color(0xFF2D6C5D),
    /** Supporting sky tone. */
    val tertiary: Color = Color(0xFF356696),
    /** Destructive action and error colour. */
    val danger: Color = Color(0xFFB23A48),
    val textPrimary: Color = Color(0xFF2A242B),
    val textSecondary: Color = Color(0xFF5C5360),
    val textMuted: Color = Color(0xFF665C6A),
    /** Soft clay seam / border colour. */
    val outline: Color = Color(0xFFD6CAC1),
    /** Text and icons placed on [accent]. */
    val onAccent: Color = Color(0xFFFFFFFF),
    /** A pale violet wash used by ambient backgrounds. */
    val ambient: Color = Color(0xFFE7DEF4),
    /** Semantic file-kind tints; light values are >= 4.9:1 on every light surface. */
    val fileImageTint: Color = Color(0xFFB3184F),
    val fileVideoTint: Color = Color(0xFF6243BC),
    val fileAudioTint: Color = Color(0xFF006672),
    val fileDocumentTint: Color = Color(0xFF8A5200),
    val fileArchiveTint: Color = Color(0xFF623DB8),
    val fileApkTint: Color = Color(0xFF256C2A),
    val fileTextTint: Color = Color(0xFF0E58A8),
    val fileOtherTint: Color = Color(0xFF49616C),
) {
    /** Highlight-to-shadow accent ramp used by clay buttons and progress bars. */
    val accentGradient: List<Color>
        get() = listOf(accentBright, accent, accentDeep)

    companion object {
        /** Warm light clay used by Light mode and light system themes. */
        val Light: ClayPalette = ClayPalette()

        /** Low-light clay with the same geometry and accessible contrast. */
        val Dark: ClayPalette = ClayPalette(
            background = Color(0xFF17151C),
            surface = Color(0xFF211E27),
            surfaceRaised = Color(0xFF2B2733),
            surfaceSoft = Color(0xFF37313F),
            accent = Color(0xFFA99BF5),
            accentBright = Color(0xFFC9BFFF),
            accentDeep = Color(0xFFD8D0FF),
            secondary = Color(0xFF7FD8C0),
            tertiary = Color(0xFF8FC5F5),
            danger = Color(0xFFFF9AA6),
            textPrimary = Color(0xFFF6F1FA),
            textSecondary = Color(0xFFC8BFD2),
            textMuted = Color(0xFFA79BB3),
            outline = Color(0xFF4A4256),
            onAccent = Color(0xFF211A35),
            ambient = Color(0xFF3B2F5C),
            fileImageTint = Color(0xFFF48FB1),
            fileVideoTint = Color(0xFFB39DDB),
            fileAudioTint = Color(0xFF4DD0E1),
            fileDocumentTint = Color(0xFFFFB74D),
            fileArchiveTint = Color(0xFFA995F0),
            fileApkTint = Color(0xFF81C784),
            fileTextTint = Color(0xFF90CAF9),
            fileOtherTint = Color(0xFFB0BEC5),
        )
    }
}

/**
 * Geometry and shape tokens for the clay design language. Rounded, generous
 * corners and a whisper-thin border keep layered surfaces feeling hand-shaped.
 */
@Immutable
data class ClaySpec(
    val id: String = "CLAY",
    val name: String = "Clay",
    val cornerSmall: Dp = 16.dp,
    val cornerMedium: Dp = 24.dp,
    val cornerLarge: Dp = 32.dp,
    val cornerExtraLarge: Dp = 40.dp,
    /** Border weight for cards, fields, chips and buttons. */
    val border: Dp = 1.dp,
    /** Base card depth; all elevation tokens scale from this value. */
    val shadow: Dp = 12.dp,
) {
    /** Soft depth for chips, fields and compact controls. */
    val elevationSoft: Dp
        get() = shadow * 0.5f

    /** Resting depth for cards and the bottom navigation bar. */
    val elevationCard: Dp
        get() = shadow

    /** Raised depth for dialogs, bottom sheets and the floating action button. */
    val elevationRaised: Dp
        get() = shadow * 1.5f

    /** Pressed depth used while a tactile control is held down. */
    val elevationPressed: Dp
        get() = shadow * 0.25f

    companion object {
        val Default: ClaySpec = ClaySpec()
    }
}
