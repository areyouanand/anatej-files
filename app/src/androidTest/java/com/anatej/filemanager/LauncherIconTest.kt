package com.anatej.filemanager

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class LauncherIconTest {
    @Test
    fun adaptiveArtworkFitsCircularSafeZone() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (id in listOf(R.mipmap.ic_launcher, R.mipmap.ic_launcher_round)) {
            val icon = context.getDrawable(id) as AdaptiveIconDrawable
            val layers = listOfNotNull(icon.foreground, context.getDrawable(R.drawable.ic_launcher_monochrome))
            for (layer in layers) {
                val image = Bitmap.createBitmap(432, 432, Bitmap.Config.ARGB_8888)
                layer.setBounds(0, 0, 432, 432)
                layer.draw(Canvas(image))
                var opaque = 0
                for (y in 0 until 432) for (x in 0 until 432) {
                    if (Color.alpha(image.getPixel(x, y)) < 128) continue
                    opaque++
                    val dx = x + .5 - 216
                    val dy = y + .5 - 216
                    assertTrue(dx * dx + dy * dy <= 132 * 132)
                }
                assertTrue(opaque > 24000)
            }
        }
    }
}
