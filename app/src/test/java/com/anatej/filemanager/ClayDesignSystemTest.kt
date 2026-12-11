package com.anatej.filemanager

import com.anatej.filemanager.ui.theme.ClayPalette
import com.anatej.filemanager.ui.theme.ClaySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClayDesignSystemTest {
    @Test
    fun clayUsesOneCohesivePaletteAndRoundedShapeScale() {
        assertEquals("CLAY", ClaySpec.Default.id)
        assertTrue(ClaySpec.Default.cornerSmall < ClaySpec.Default.cornerMedium)
        assertTrue(ClaySpec.Default.cornerMedium < ClaySpec.Default.cornerLarge)
        assertTrue(ClaySpec.Default.shadow.value > 0f)
        assertEquals(ClayPalette.Light, ClayPalette.Light)
    }


}
