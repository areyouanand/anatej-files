package com.anatej.filemanager.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * A standalone accent gradient. Selecting one replaces the theme's accent,
 * bright/deep variants and gradient, while the theme's surfaces and fonts stay.
 */
@Immutable
data class AccentGradient(
    val id: String,
    val name: String,
    val colors: List<Color>,
) {
    val accent: Color get() = colors[1]
    val bright: Color get() = colors[0]
    val deep: Color get() = colors[2]

    fun applyTo(palette: AnatejPalette): AnatejPalette = palette.copy(
        accent = accent,
        accentBright = bright,
        accentDeep = deep,
        onAccent = if (accent.luminance() > 0.45f) Color(0xFF0A0A0A) else Color(0xFFF7F5EF),
        accentGradient = colors,
    )
}

object AccentCatalog {
    val all: List<AccentGradient> = listOf(
        AccentGradient(
            "GOLD",
            "Gold",
            listOf(Color(0xFFF0D48A), Color(0xFFD8B45A), Color(0xFF9C7C2E)),
        ),
        AccentGradient(
            "EMERALD",
            "Emerald",
            listOf(Color(0xFFA8FFC0), Color(0xFF35FF7A), Color(0xFF0E9F49)),
        ),
        AccentGradient(
            "CYAN",
            "Cyan",
            listOf(Color(0xFFA5F3FC), Color(0xFF22D3EE), Color(0xFF0891B2)),
        ),
        AccentGradient(
            "MAGENTA",
            "Magenta",
            listOf(Color(0xFFFF8FB8), Color(0xFFFF2A6D), Color(0xFFB0003F)),
        ),
        AccentGradient(
            "VIOLET",
            "Violet",
            listOf(Color(0xFFDDD6FE), Color(0xFF8B5CF6), Color(0xFF5B21B6)),
        ),
        AccentGradient(
            "SUNSET",
            "Sunset",
            listOf(Color(0xFFFDBA74), Color(0xFFF97316), Color(0xFFC2410C)),
        ),
        AccentGradient(
            "ICE",
            "Ice",
            listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF2563EB)),
        ),
        AccentGradient(
            "ROSE",
            "Rose",
            listOf(Color(0xFFFFD1E0), Color(0xFFF4A6C0), Color(0xFFB85C7E)),
        ),
        AccentGradient(
            "TOXIC",
            "Toxic",
            listOf(Color(0xFFE8FF80), Color(0xFFC6FF00), Color(0xFF7CB300)),
        ),
    )

    fun byId(id: String?): AccentGradient? =
        id?.let { wanted -> all.firstOrNull { it.id.equals(wanted, ignoreCase = true) } }
}
