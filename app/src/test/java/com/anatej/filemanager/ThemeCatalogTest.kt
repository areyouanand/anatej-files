package com.anatej.filemanager

import com.anatej.filemanager.ui.theme.AccentCatalog
import com.anatej.filemanager.ui.theme.AmbientEffect
import com.anatej.filemanager.ui.theme.CornerStyle
import com.anatej.filemanager.ui.theme.HomeLayoutStyle
import com.anatej.filemanager.ui.theme.ThemeCatalog
import com.anatej.filemanager.ui.theme.anatejShapes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.foundation.shape.CutCornerShape

class ThemeCatalogTest {

    @Test
    fun `six themes are present with unique identity`() {
        assertEquals(6, ThemeCatalog.specs.size)
        assertEquals(6, ThemeCatalog.specs.map { it.id }.toSet().size)
        assertEquals(6, ThemeCatalog.specs.map { it.name }.toSet().size)
    }

    @Test
    fun `unknown theme falls back to obsidian`() {
        assertSame(ThemeCatalog.OBSIDIAN, ThemeCatalog.byId("does-not-exist"))
        assertSame(ThemeCatalog.OBSIDIAN, ThemeCatalog.byId(null))
        assertSame(ThemeCatalog.MATRIX, ThemeCatalog.byId("matrix"))
    }

    @Test
    fun `every theme has a complete accent gradient`() {
        ThemeCatalog.specs.forEach { spec ->
            assertEquals(3, spec.palette.accentGradient.size)
            assertTrue(spec.palette.accent.alpha > 0f)
            assertTrue(spec.tagline.isNotBlank())
        }
    }

    @Test
    fun `nine accent gradients are available`() {
        assertEquals(9, AccentCatalog.all.size)
        assertEquals(9, AccentCatalog.all.map { it.id }.toSet().size)
        assertNotNull(AccentCatalog.byId("gold"))
        assertEquals(null, AccentCatalog.byId("missing"))
    }

    @Test
    fun `corner styles match the curated themes`() {
        assertEquals(CornerStyle.ROUNDED, ThemeCatalog.OBSIDIAN.cornerStyle)
        assertEquals(CornerStyle.TERMINAL, ThemeCatalog.MATRIX.cornerStyle)
        assertEquals(CornerStyle.CUT, ThemeCatalog.CYBERPUNK.cornerStyle)
        assertEquals(CornerStyle.ROUNDED, ThemeCatalog.NORD.cornerStyle)
        assertEquals(CornerStyle.ROUNDED, ThemeCatalog.SAKURA.cornerStyle)
        assertEquals(CornerStyle.TERMINAL, ThemeCatalog.AMBER.cornerStyle)
    }

    @Test
    fun `cyberpunk uses chamfered material shapes`() {
        val shapes = anatejShapes(ThemeCatalog.CYBERPUNK)
        assertTrue(shapes.extraLarge is CutCornerShape)
        val obsidian = anatejShapes(ThemeCatalog.OBSIDIAN)
        assertTrue(obsidian.extraLarge !is CutCornerShape)
    }

    @Test
    fun `ambient effects and home layouts are mapped per theme`() {
        assertEquals(AmbientEffect.GOLD_EMBERS, ThemeCatalog.OBSIDIAN.ambientEffect)
        assertEquals(AmbientEffect.MATRIX_RAIN, ThemeCatalog.MATRIX.ambientEffect)
        assertEquals(AmbientEffect.CYBER_GRID, ThemeCatalog.CYBERPUNK.ambientEffect)
        assertEquals(AmbientEffect.AURORA_WAVES, ThemeCatalog.NORD.ambientEffect)
        assertEquals(AmbientEffect.SAKURA_PETALS, ThemeCatalog.SAKURA.ambientEffect)
        assertEquals(AmbientEffect.CRT_SCANLINES, ThemeCatalog.AMBER.ambientEffect)

        assertEquals(HomeLayoutStyle.LUXURY_CARDS, ThemeCatalog.OBSIDIAN.homeLayout)
        assertEquals(HomeLayoutStyle.TERMINAL_LOG, ThemeCatalog.MATRIX.homeLayout)
        assertEquals(HomeLayoutStyle.CYBER_GRID, ThemeCatalog.CYBERPUNK.homeLayout)
        assertEquals(HomeLayoutStyle.NORD_BENTO, ThemeCatalog.NORD.homeLayout)
        assertEquals(HomeLayoutStyle.EDITORIAL_STACK, ThemeCatalog.SAKURA.homeLayout)
        assertEquals(HomeLayoutStyle.CRT_LEDGER, ThemeCatalog.AMBER.homeLayout)
    }
}
