package com.anatej.filemanager

import androidx.compose.ui.graphics.Color
import com.anatej.filemanager.core.ClayAccent
import com.anatej.filemanager.core.ShadowDepth
import com.anatej.filemanager.core.ThemeBackup
import com.anatej.filemanager.core.ThemeMode
import com.anatej.filemanager.core.ThemeSettingsSnapshot
import com.anatej.filemanager.ui.theme.claySpecFor
import com.anatej.filemanager.ui.theme.contrast
import com.anatej.filemanager.ui.theme.resolveClayPalette
import com.anatej.filemanager.ui.theme.resolveDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClayThemeFeaturesTest {
    @Test
    fun scheduleWrapsAcrossMidnightAndHonorsStartEqualsEnd() {
        assertTrue(resolveDarkTheme(ThemeMode.SCHEDULE, false, 22, 7, 23 * 60))
        assertTrue(resolveDarkTheme(ThemeMode.SCHEDULE, false, 22, 7, 6 * 60))
        assertFalse(resolveDarkTheme(ThemeMode.SCHEDULE, false, 22, 7, 12 * 60))
        assertFalse(resolveDarkTheme(ThemeMode.SCHEDULE, true, 8, 8, 9 * 60))
        assertTrue(resolveDarkTheme(ThemeMode.SYSTEM, true, 22, 7, 12 * 60))
        assertFalse(resolveDarkTheme(ThemeMode.SYSTEM, false, 22, 7, 23 * 60))
    }

    @Test
    fun everyAccentKeepsReadableAccentTextInBothModes() {
        for (dark in listOf(false, true)) {
            for (accent in ClayAccent.entries) {
                val palette = resolveClayPalette(dark, accent, null, highContrast = false, amoled = false)
                listOf(palette.background, palette.surface, palette.surfaceRaised, palette.surfaceSoft).forEach { surface ->
                    assertTrue("$accent dark=$dark", contrast(palette.accent, surface) >= 4.5f)
                }
                assertTrue("$accent onAccent", contrast(palette.onAccent, palette.accent) >= 4.5f)
            }
        }
    }

    @Test
    fun highContrastAndAmoledProduceDistinctReadablePalettes() {
        val normal = resolveClayPalette(true, ClayAccent.LAVENDER, null, highContrast = false, amoled = false)
        val amoled = resolveClayPalette(true, ClayAccent.LAVENDER, null, highContrast = false, amoled = true)
        val high = resolveClayPalette(true, ClayAccent.LAVENDER, null, highContrast = true, amoled = false)
        assertEquals(Color(0xFF000000), amoled.background)
        assertTrue(contrast(high.textPrimary, high.background) > contrast(normal.textPrimary, normal.background))
        assertTrue(claySpecFor(ShadowDepth.FLAT).shadow.value == 0f)
        assertTrue(claySpecFor(ShadowDepth.DEEP).shadow.value > claySpecFor(ShadowDepth.SOFT).shadow.value)
    }

    @Test
    fun themeBackupRoundTripsAllSettings() {
        val snapshot = ThemeSettingsSnapshot(
            themeMode = ThemeMode.SCHEDULE,
            accent = ClayAccent.OCEAN,
            dynamicColor = true,
            amoledDark = true,
            highContrast = true,
            shadowDepth = ShadowDepth.DEEP,
            scheduleStartHour = 21,
            scheduleEndHour = 6,
        )
        val decoded = ThemeBackup.decode(ThemeBackup.encode(snapshot)).getOrThrow()
        assertEquals(snapshot, decoded)
    }

    @Test
    fun invalidThemeBackupFailsWithoutCrashing() {
        assertTrue(ThemeBackup.decode("not json").isFailure)
        assertTrue(ThemeBackup.decode("{}").isSuccess)
    }
}
