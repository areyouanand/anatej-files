package com.anatej.filemanager

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.anatej.filemanager.ui.theme.AnatejClayTheme
import com.anatej.filemanager.ui.theme.ClayPalette
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Device-level Compose smoke test. The JVM suite cannot verify that the themed
 * Material 3 tree actually renders; this one runs on a device/emulator.
 */
@RunWith(AndroidJUnit4::class)
class SmokeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun themedComposable_rendersOnDevice() {
        composeRule.setContent {
            AnatejClayTheme(reducedMotion = true) {
                Text("Anatej Files device test")
            }
        }
        composeRule.onNodeWithText("Anatej Files device test").assertIsDisplayed()
    }

    @Test
    fun darkClayComposable_rendersOnDevice() {
        composeRule.setContent {
            AnatejClayTheme(palette = ClayPalette.Dark, reducedMotion = true) {
                Text("Anatej Files dark device test")
            }
        }
        composeRule.onNodeWithText("Anatej Files dark device test").assertIsDisplayed()
    }
}
