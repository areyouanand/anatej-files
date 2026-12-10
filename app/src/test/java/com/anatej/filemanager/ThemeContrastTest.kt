package com.anatej.filemanager

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.anatej.filemanager.ui.theme.ThemeCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun readableTextMeetsContrastTargetsOnEveryThemeSurface() {
        ThemeCatalog.specs.forEach { spec ->
            val palette = spec.palette
            listOf(palette.ink, palette.night, palette.surface, palette.surfaceRaised).forEach { background ->
                val name = spec.name + " on " + background
                assertTrue(name, contrast(palette.textPrimary, background) >= 4.5)
                assertTrue(name, contrast(palette.textSecondary, background) >= 4.5)
                // Muted text is reserved for supporting labels and metadata.
                assertTrue(name, contrast(palette.textMuted, background) >= 3.0)
            }
        }
    }

    private fun contrast(foreground: Color, background: Color): Float {
        val first = foreground.luminance()
        val second = background.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
    }
}
