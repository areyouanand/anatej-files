package com.anatej.filemanager

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.anatej.filemanager.ui.theme.ClayPalette
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun clayTextMeetsContrastTargetsOnEverySurface() {
        listOf(ClayPalette.Light, ClayPalette.Dark).forEach { palette ->
            listOf(palette.background, palette.surface, palette.surfaceRaised, palette.surfaceSoft).forEach { background ->
                assertTrue(contrast(palette.textPrimary, background) >= 4.5)
                assertTrue(contrast(palette.textSecondary, background) >= 4.5)
                assertTrue(contrast(palette.textMuted, background) >= 3.0)
                assertTrue(contrast(palette.accent, background) >= 4.5)
                assertTrue(contrast(palette.danger, background) >= 4.5)
            }
        }
    }

    @Test
    fun accentAndDestructiveControlsHaveReadableLabels() {
        listOf(ClayPalette.Light, ClayPalette.Dark).forEach { palette ->
            assertTrue(contrast(palette.onAccent, palette.accent) >= 4.5)
            assertTrue(contrast(palette.onAccent, palette.danger) >= 4.5)
        }
    }

    private fun contrast(foreground: Color, background: Color): Float {
        val first = foreground.luminance()
        val second = background.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
    }
}
