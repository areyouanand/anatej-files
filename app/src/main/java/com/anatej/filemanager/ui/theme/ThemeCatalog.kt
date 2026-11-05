package com.anatej.filemanager.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Every colour the app chrome needs. File-type and app-icon colours live in
 * `FileVisuals` and intentionally do not change with the app theme, because
 * they describe the file rather than Anatej.
 */
@Immutable
data class AnatejPalette(
    val ink: Color,
    val night: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceSoft: Color,
    val accent: Color,
    val accentBright: Color,
    val accentDeep: Color,
    val secondary: Color,
    val tertiary: Color,
    val quaternary: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val outline: Color,
    val onAccent: Color,
    val accentGradient: List<Color>,
    /** A faint wash used behind the app stage. */
    val ambient: Color,
)

@Immutable
data class AnatejTypeSpec(
    val displayFamily: FontFamily = FontFamily.Serif,
    val bodyFamily: FontFamily = FontFamily.SansSerif,
    val displayWeight: FontWeight = FontWeight.Normal,
    val labelSpacing: TextUnit = 1.2.sp,
)

@Immutable
data class AnatejShapeSpec(
    val extraSmall: Dp = 8.dp,
    val small: Dp = 12.dp,
    val medium: Dp = 18.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    /** Used for buttons, cards, dialogs and pills. */
    val border: Dp = 1.dp,
)

/** How theme chrome corners are cut: soft, chamfered or terminal-crisp. */
enum class CornerStyle(val badge: String) {
    ROUNDED("ROUNDED"),
    CUT("CHAMFERED"),
    TERMINAL("TERMINAL"),
}

/** How file and home lists render for a theme. */
enum class HomeLayoutStyle(val label: String) {
    LUXURY_CARDS("Vault Cards"),
    TERMINAL_LOG("Terminal Log"),
    CYBER_GRID("2-Col Cyber Deck"),
    CRT_LEDGER("CRT Ledger"),
    NORD_BENTO("Frosted Bento"),
    EDITORIAL_STACK("Editorial Stack"),
}

/** The moving (or static) background treatment that belongs to a theme. */
enum class AmbientEffect(val label: String) {
    GOLD_EMBERS("Gold embers"),
    MATRIX_RAIN("1/0 Rain"),
    CYBER_GRID("Neon grid"),
    CRT_SCANLINES("CRT scanlines"),
    AURORA_WAVES("Aurora waves"),
    SAKURA_PETALS("Petal drift"),
}

@Immutable
data class AnatejThemeSpec(
    val id: String,
    val name: String,
    val tagline: String,
    val palette: AnatejPalette,
    val type: AnatejTypeSpec,
    val shape: AnatejShapeSpec = AnatejShapeSpec(),
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    val ambientEffect: AmbientEffect = AmbientEffect.GOLD_EMBERS,
    val homeLayout: HomeLayoutStyle = HomeLayoutStyle.LUXURY_CARDS,
)

/**
 * The six built-in themes shared with Anatej Wallet. Obsidian is the original
 * charcoal/gold look. The others differ in palette, typeface, corner language
 * and ambient motion, not merely in hue.
 */
object ThemeCatalog {

    val OBSIDIAN = AnatejThemeSpec(
        id = "OBSIDIAN",
        name = "Obsidian Gold",
        tagline = "Charcoal, gold and quiet serif",
        palette = AnatejPalette(
            ink = Color(0xFF070A0D),
            night = Color(0xFF0B0F14),
            surface = Color(0xFF111820),
            surfaceRaised = Color(0xFF18212B),
            surfaceSoft = Color(0xFF202B37),
            accent = Color(0xFFD8B45A),
            accentBright = Color(0xFFF0D48A),
            accentDeep = Color(0xFF9C7C2E),
            secondary = Color(0xFF5EEAD4),
            tertiary = Color(0xFF7DD3FC),
            quaternary = Color(0xFFC4B5FD),
            danger = Color(0xFFFCA5A5),
            textPrimary = Color(0xFFF3F1EA),
            textSecondary = Color(0xFFA8B1BC),
            textMuted = Color(0xFF6E7A87),
            outline = Color(0xFF2A3542),
            onAccent = Color(0xFF231A05),
            accentGradient = listOf(
                Color(0xFFF0D48A),
                Color(0xFFD8B45A),
                Color(0xFF9C7C2E),
            ),
            ambient = Color(0xFF2A2413),
        ),
        type = AnatejTypeSpec(),
        cornerStyle = CornerStyle.ROUNDED,
        ambientEffect = AmbientEffect.GOLD_EMBERS,
        homeLayout = HomeLayoutStyle.LUXURY_CARDS,
    )

    val MATRIX = AnatejThemeSpec(
        id = "MATRIX",
        name = "Matrix",
        tagline = "Terminal green, monospace, scanline calm",
        palette = AnatejPalette(
            ink = Color(0xFF020604),
            night = Color(0xFF040B07),
            surface = Color(0xFF07130C),
            surfaceRaised = Color(0xFF0B1F13),
            surfaceSoft = Color(0xFF10301D),
            accent = Color(0xFF35FF7A),
            accentBright = Color(0xFFA8FFC0),
            accentDeep = Color(0xFF0E9F49),
            secondary = Color(0xFF00E5A8),
            tertiary = Color(0xFF7CFFB2),
            quaternary = Color(0xFFB6FFDA),
            danger = Color(0xFFFF6B6B),
            textPrimary = Color(0xFFD7FFE4),
            textSecondary = Color(0xFF8FC9A5),
            textMuted = Color(0xFF4F8A63),
            outline = Color(0xFF123A22),
            onAccent = Color(0xFF021A0B),
            accentGradient = listOf(
                Color(0xFFA8FFC0),
                Color(0xFF35FF7A),
                Color(0xFF0E9F49),
            ),
            ambient = Color(0xFF0A3A1B),
        ),
        type = AnatejTypeSpec(
            displayFamily = FontFamily.Monospace,
            bodyFamily = FontFamily.Monospace,
            displayWeight = FontWeight.SemiBold,
            labelSpacing = 1.8.sp,
        ),
        shape = AnatejShapeSpec(
            extraSmall = 2.dp,
            small = 3.dp,
            medium = 4.dp,
            large = 6.dp,
            extraLarge = 8.dp,
            border = 1.6.dp,
        ),
        cornerStyle = CornerStyle.TERMINAL,
        ambientEffect = AmbientEffect.MATRIX_RAIN,
        homeLayout = HomeLayoutStyle.TERMINAL_LOG,
    )

    val CYBERPUNK = AnatejThemeSpec(
        id = "CYBERPUNK",
        name = "Cyberpunk",
        tagline = "Neon magenta and cyan, heavy display",
        palette = AnatejPalette(
            ink = Color(0xFF05030C),
            night = Color(0xFF0A0614),
            surface = Color(0xFF120B22),
            surfaceRaised = Color(0xFF1B1033),
            surfaceSoft = Color(0xFF2A1850),
            accent = Color(0xFFFF2A6D),
            accentBright = Color(0xFFFF8FB8),
            accentDeep = Color(0xFFB0003F),
            secondary = Color(0xFF05D9E8),
            tertiary = Color(0xFFD1F7FF),
            quaternary = Color(0xFFF9F871),
            danger = Color(0xFFFF5C5C),
            textPrimary = Color(0xFFF5E9FF),
            textSecondary = Color(0xFFB9A8D6),
            textMuted = Color(0xFF7C6B9E),
            outline = Color(0xFF3A2560),
            onAccent = Color(0xFF1A0410),
            accentGradient = listOf(
                Color(0xFFFF8FB8),
                Color(0xFFFF2A6D),
                Color(0xFF05D9E8),
            ),
            ambient = Color(0xFF2A0B3F),
        ),
        type = AnatejTypeSpec(
            displayFamily = FontFamily.SansSerif,
            bodyFamily = FontFamily.SansSerif,
            displayWeight = FontWeight.Black,
            labelSpacing = 1.4.sp,
        ),
        shape = AnatejShapeSpec(
            extraSmall = 4.dp,
            small = 6.dp,
            medium = 8.dp,
            large = 12.dp,
            extraLarge = 14.dp,
            border = 1.5.dp,
        ),
        cornerStyle = CornerStyle.CUT,
        ambientEffect = AmbientEffect.CYBER_GRID,
        homeLayout = HomeLayoutStyle.CYBER_GRID,
    )

    val NORD = AnatejThemeSpec(
        id = "NORD",
        name = "Nord Aurora",
        tagline = "Arctic frost, hairline borders and aurora light",
        palette = AnatejPalette(
            ink = Color(0xFF0B1016),
            night = Color(0xFF111820),
            surface = Color(0xFF172230),
            surfaceRaised = Color(0xFF1F2C3C),
            surfaceSoft = Color(0xFF28394C),
            accent = Color(0xFF88C0D0),
            accentBright = Color(0xFFBFE3EE),
            accentDeep = Color(0xFF5E81AC),
            secondary = Color(0xFFA3BE8C),
            tertiary = Color(0xFF81A1C1),
            quaternary = Color(0xFFB48EAD),
            danger = Color(0xFFBF616A),
            textPrimary = Color(0xFFECEFF4),
            textSecondary = Color(0xFFB8C5D6),
            textMuted = Color(0xFF7E8FA3),
            outline = Color(0xFF2E3F52),
            onAccent = Color(0xFF0B1016),
            accentGradient = listOf(
                Color(0xFFBFE3EE),
                Color(0xFF88C0D0),
                Color(0xFF5E81AC),
            ),
            ambient = Color(0xFF163046),
        ),
        type = AnatejTypeSpec(
            displayFamily = FontFamily.SansSerif,
            bodyFamily = FontFamily.SansSerif,
            displayWeight = FontWeight.Light,
            labelSpacing = 1.0.sp,
        ),
        shape = AnatejShapeSpec(
            extraSmall = 10.dp,
            small = 14.dp,
            medium = 18.dp,
            large = 22.dp,
            extraLarge = 26.dp,
            border = 0.9.dp,
        ),
        cornerStyle = CornerStyle.ROUNDED,
        ambientEffect = AmbientEffect.AURORA_WAVES,
        homeLayout = HomeLayoutStyle.NORD_BENTO,
    )

    val SAKURA = AnatejThemeSpec(
        id = "SAKURA",
        name = "Sakura Drift",
        tagline = "Drifting rose petals, cream and soft serif",
        palette = AnatejPalette(
            ink = Color(0xFF120A0E),
            night = Color(0xFF1A0F15),
            surface = Color(0xFF24141C),
            surfaceRaised = Color(0xFF301A25),
            surfaceSoft = Color(0xFF3D2330),
            accent = Color(0xFFF4A6C0),
            accentBright = Color(0xFFFFD1E0),
            accentDeep = Color(0xFFB85C7E),
            secondary = Color(0xFFF7C8A0),
            tertiary = Color(0xFFD8B4FE),
            quaternary = Color(0xFFFFE0A3),
            danger = Color(0xFFFF6B6B),
            textPrimary = Color(0xFFFFF1F6),
            textSecondary = Color(0xFFD8B8C4),
            textMuted = Color(0xFF9A7381),
            outline = Color(0xFF4A2A38),
            onAccent = Color(0xFF2A0A14),
            accentGradient = listOf(
                Color(0xFFFFD1E0),
                Color(0xFFF4A6C0),
                Color(0xFFB85C7E),
            ),
            ambient = Color(0xFF3A1424),
        ),
        type = AnatejTypeSpec(
            displayFamily = FontFamily.Serif,
            bodyFamily = FontFamily.SansSerif,
            displayWeight = FontWeight.Normal,
            labelSpacing = 1.2.sp,
        ),
        shape = AnatejShapeSpec(
            extraSmall = 14.dp,
            small = 20.dp,
            medium = 26.dp,
            large = 30.dp,
            extraLarge = 34.dp,
            border = 1.dp,
        ),
        cornerStyle = CornerStyle.ROUNDED,
        ambientEffect = AmbientEffect.SAKURA_PETALS,
        homeLayout = HomeLayoutStyle.EDITORIAL_STACK,
    )

    val AMBER = AnatejThemeSpec(
        id = "AMBER",
        name = "Amber CRT",
        tagline = "Warm phosphor, monospace, retro terminal",
        palette = AnatejPalette(
            ink = Color(0xFF0A0702),
            night = Color(0xFF120D05),
            surface = Color(0xFF1B1308),
            surfaceRaised = Color(0xFF281B0C),
            surfaceSoft = Color(0xFF362410),
            accent = Color(0xFFFFB000),
            accentBright = Color(0xFFFFD166),
            accentDeep = Color(0xFFB86E00),
            secondary = Color(0xFFFF8C42),
            tertiary = Color(0xFFFFE0A3),
            quaternary = Color(0xFF9CFF57),
            danger = Color(0xFFFF5C5C),
            textPrimary = Color(0xFFFFE8BF),
            textSecondary = Color(0xFFC9A96E),
            textMuted = Color(0xFF8A6E42),
            outline = Color(0xFF4A3518),
            onAccent = Color(0xFF1A1002),
            accentGradient = listOf(
                Color(0xFFFFD166),
                Color(0xFFFFB000),
                Color(0xFFB86E00),
            ),
            ambient = Color(0xFF3A2405),
        ),
        type = AnatejTypeSpec(
            displayFamily = FontFamily.Monospace,
            bodyFamily = FontFamily.Monospace,
            displayWeight = FontWeight.SemiBold,
            labelSpacing = 1.6.sp,
        ),
        shape = AnatejShapeSpec(
            extraSmall = 3.dp,
            small = 5.dp,
            medium = 7.dp,
            large = 9.dp,
            extraLarge = 11.dp,
            border = 1.3.dp,
        ),
        cornerStyle = CornerStyle.TERMINAL,
        ambientEffect = AmbientEffect.CRT_SCANLINES,
        homeLayout = HomeLayoutStyle.CRT_LEDGER,
    )

    val specs: List<AnatejThemeSpec> = listOf(OBSIDIAN, MATRIX, CYBERPUNK, NORD, SAKURA, AMBER)

    val default: AnatejThemeSpec = OBSIDIAN

    fun byId(id: String?): AnatejThemeSpec =
        specs.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: default
}
