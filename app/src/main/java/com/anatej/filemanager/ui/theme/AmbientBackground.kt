package com.anatej.filemanager.ui.theme

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

/**
 * A single deterministic frame time used for the STATIC motion mode. Keeping it
 * constant means the background is identical on every launch without starting
 * an animation loop.
 */
private const val STATIC_TIME = 42_000L

/**
 * Draws the active theme's ambient effect behind the app content. Reads
 * [LocalAnatejAmbientMotion] so the whole app honours the user's motion setting:
 * ANIMATED runs at ~30 fps, STATIC draws one frame, OFF draws nothing.
 */
@Composable
fun AnatejAmbientLayer(modifier: Modifier = Modifier) {
    val palette = LocalAnatejPalette.current
    val effect = LocalAnatejSpec.current.ambientEffect
    val motion = LocalAnatejAmbientMotion.current
    if (motion == MOTION_OFF) return

    val animated = motion == MOTION_ANIMATED
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val textSizePx = with(density) { 13.sp.toPx() }
    val paint = remember(textSizePx) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = textSizePx
        }
    }

    val time by produceState(initialValue = if (animated) 0L else STATIC_TIME, motion) {
        if (!animated) {
            value = STATIC_TIME
            return@produceState
        }
        val lifecycle = lifecycleOwner.lifecycle
        var last = 0L
        while (true) {
            if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                delay(120)
                continue
            }
            withFrameMillis { frame ->
                if (frame - last >= 33L) {
                    last = frame
                    value = frame
                }
            }
        }
    }

    Canvas(modifier = modifier) {
        drawAmbient(effect, time, palette, paint, textSizePx)
    }
}

private fun DrawScope.drawAmbient(
    effect: AmbientEffect,
    time: Long,
    palette: AnatejPalette,
    paint: Paint,
    textSizePx: Float,
) {
    when (effect) {
        AmbientEffect.MATRIX_RAIN -> drawMatrixRain(time, palette, paint, textSizePx)
        AmbientEffect.CYBER_GRID -> drawCyberGrid(time, palette)
        AmbientEffect.CRT_SCANLINES -> drawCrtScanlines(time, palette)
        AmbientEffect.GOLD_EMBERS -> drawGoldEmbers(time, palette)
        AmbientEffect.AURORA_WAVES -> drawAuroraWaves(time, palette)
        AmbientEffect.SAKURA_PETALS -> drawSakuraPetals(time, palette)
    }
}

// ---------------------------------------------------------------- matrix rain

private fun DrawScope.drawMatrixRain(
    time: Long,
    palette: AnatejPalette,
    paint: Paint,
    textSizePx: Float,
) {
    val spacing = 22.dp.toPx()
    val columns = ceil(size.width / spacing).toInt().coerceAtLeast(1)
    val lineHeight = textSizePx * 1.15f
    val seconds = time / 1000f
    val bucket = (time / 250L).toInt()

    for (column in 0 until columns) {
        val seed = unitHash(column, 19)
        val speed = 45f + seed * 95f
        val streamLength = 8 + (unitHash(column, 41) * 11f).toInt().coerceIn(0, 10)
        val total = size.height + streamLength * lineHeight
        val headY = ((seconds * speed + unitHash(column, 7) * total) % total) -
            streamLength * lineHeight
        val x = column * spacing + spacing * 0.3f

        for (row in 0 until streamLength) {
            val y = headY - row * lineHeight
            if (y < -lineHeight || y > size.height + lineHeight) continue
            val bit = if (unitHash(column, row, bucket) > 0.5f) "1" else "0"
            paint.textSize = textSizePx
            when {
                row == 0 -> paint.color =
                    palette.accentBright.copy(alpha = 0.55f).toArgb()

                row <= 3 -> paint.color = palette.accent.copy(alpha = 0.35f).toArgb()

                else -> {
                    val fade = 1f - (row - 3f) / (streamLength - 3f).coerceAtLeast(1f)
                    paint.color = palette.accentDeep
                        .copy(alpha = (0.06f * fade).coerceIn(0f, 0.06f))
                        .toArgb()
                }
            }
            drawContext.canvas.nativeCanvas.drawText(bit, x, y, paint)
        }
    }
}

// ----------------------------------------------------------------- cyber grid

private fun DrawScope.drawCyberGrid(time: Long, palette: AnatejPalette) {
    val horizon = size.height * 0.62f
    val vanishing = Offset(size.width / 2f, horizon)
    val accent = palette.accent.copy(alpha = 0.16f)
    val secondary = palette.secondary.copy(alpha = 0.18f)

    drawLine(
        color = palette.secondary.copy(alpha = 0.32f),
        start = Offset(0f, horizon),
        end = Offset(size.width, horizon),
        strokeWidth = 1.4.dp.toPx(),
    )

    val rays = 13
    for (i in 0..rays) {
        val x = size.width * (i / rays.toFloat())
        drawLine(accent, vanishing, Offset(x, size.height), 1f)
    }

    val scroll = (time % 2000L) / 2000f
    for (i in 0..8) {
        val f = ((i + scroll) / 8f).coerceIn(0f, 1f)
        val y = horizon + (size.height - horizon) * f * f
        drawLine(
            color = secondary,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = (0.8f + f * 1.4f).dp.toPx(),
        )
    }

    for (i in 0 until 4) {
        val phase = ((time / 9000f) + i * 0.23f) % 1f
        val y = size.height * (0.14f + phase * 0.8f)
        val color = if (i % 2 == 0) palette.secondary else palette.accent
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = 0.10f),
                    color.copy(alpha = 0.24f),
                    color.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
            ),
            topLeft = Offset(0f, y),
            size = Size(size.width, 1.6.dp.toPx()),
        )
    }
}

// --------------------------------------------------------------- CRT scanlines

private fun DrawScope.drawCrtScanlines(time: Long, palette: AnatejPalette) {
    val step = 4.dp.toPx()
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = palette.accent.copy(alpha = 0.045f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f,
        )
        y += step
    }

    val roll = ((time % 9000L) / 9000f) * (size.height + 160.dp.toPx())
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                palette.accent.copy(alpha = 0.07f),
                Color.Transparent,
            ),
            startY = roll - 90.dp.toPx(),
            endY = roll + 90.dp.toPx(),
        ),
        topLeft = Offset(0f, roll - 90.dp.toPx()),
        size = Size(size.width, 180.dp.toPx()),
    )

    for (i in 0 until 18) {
        val seed = unitHash(i, 3)
        val px = unitHash(i, 11) * size.width +
            sin(time / 2400f + seed * PI.toFloat()) * 12.dp.toPx()
        val py = size.height - ((time / 22f * (0.3f + seed) + unitHash(i, 13) * size.height) %
            (size.height + 60.dp.toPx()))
        val radius = (1.1f + seed * 1.8f).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accentBright.copy(alpha = 0.16f),
                    Color.Transparent,
                ),
                center = Offset(px, py),
                radius = radius * 4f,
            ),
            radius = radius * 4f,
            center = Offset(px, py),
        )
    }

    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                palette.ink.copy(alpha = 0.20f),
                Color.Black.copy(alpha = 0.45f),
            ),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.maxDimension * 0.72f,
        ),
    )
}

// --------------------------------------------------------------- gold embers

private fun DrawScope.drawGoldEmbers(time: Long, palette: AnatejPalette) {
    val seconds = time / 1000f
    for (i in 0 until 28) {
        val seed = unitHash(i, 5)
        val speed = 10f + seed * 22f
        val progress = ((seconds * speed + unitHash(i, 17) * size.height) %
            (size.height + 120.dp.toPx())) / (size.height + 120.dp.toPx())
        val y = size.height + 60.dp.toPx() - progress * (size.height + 120.dp.toPx())
        val baseX = unitHash(i, 23) * size.width
        val sway = sin(seconds * (0.25f + seed * 0.4f) + seed * 6.28f) * 16.dp.toPx()
        val x = baseX + sway
        val radius = (2.2f + seed * 4.6f).dp.toPx()
        val glow = (0.10f + seed * 0.10f).coerceAtMost(0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accentBright.copy(alpha = glow),
                    palette.accent.copy(alpha = glow * 0.5f),
                    Color.Transparent,
                ),
                center = Offset(x, y),
                radius = radius * 2.6f,
            ),
            radius = radius * 2.6f,
            center = Offset(x, y),
        )
    }
}

// -------------------------------------------------------------- aurora waves

private fun DrawScope.drawAuroraWaves(time: Long, palette: AnatejPalette) {
    val seconds = time / 1000f
    val colors = listOf(palette.accent, palette.secondary, palette.tertiary)
    for (layer in 0 until 3) {
        val baseY = size.height * (0.10f + layer * 0.11f)
        val amplitude = (22f + layer * 10f).dp.toPx()
        val color = colors[layer % colors.size]
        val path = Path()
        path.moveTo(0f, baseY)
        val steps = 26
        for (i in 0..steps) {
            val x = size.width * (i / steps.toFloat())
            val wave = sin(
                i / steps.toFloat() * PI.toFloat() * 2.4f +
                    seconds * (0.22f + layer * 0.07f) + layer * 1.7f,
            ) * amplitude
            path.lineTo(x, baseY + wave)
        }
        path.lineTo(size.width, baseY + amplitude * 2.8f)
        path.lineTo(0f, baseY + amplitude * 2.8f)
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = 0.20f),
                    color.copy(alpha = 0.07f),
                    Color.Transparent,
                ),
                startY = baseY - amplitude,
                endY = baseY + amplitude * 2.8f,
            ),
        )
    }
}

// -------------------------------------------------------------- sakura petals

private fun DrawScope.drawSakuraPetals(time: Long, palette: AnatejPalette) {
    val seconds = time / 1000f
    for (i in 0 until 22) {
        val seed = unitHash(i, 29)
        val speed = 18f + seed * 26f
        val progress = ((seconds * speed + unitHash(i, 31) * (size.height + 160.dp.toPx())) %
            (size.height + 160.dp.toPx())) / (size.height + 160.dp.toPx())
        val y = -40.dp.toPx() + progress * (size.height + 160.dp.toPx())
        val sway = sin(seconds * (0.7f + seed) + seed * 5f) * 26.dp.toPx()
        val drift = progress * size.width * 0.35f
        val x = unitHash(i, 37) * size.width * 0.7f + drift + sway
        val petalW = (7f + seed * 5f).dp.toPx()
        val petalH = petalW * 0.62f
        val angle = seconds * (18f + seed * 30f) + seed * 180f
        rotate(degrees = angle, pivot = Offset(x, y)) {
            drawOval(
                color = palette.accent.copy(alpha = 0.10f + seed * 0.12f),
                topLeft = Offset(x - petalW / 2f, y - petalH / 2f),
                size = Size(petalW, petalH),
            )
        }
    }
}

// -------------------------------------------------------------------- hashing

/** Stable pseudo-random value in 0..1 so the effects look identical every run. */
private fun unitHash(vararg values: Int): Float {
    var h = 17
    values.forEach { value -> h = h * 31 + value }
    h = h xor (h ushr 15)
    h *= 0x85EBCA6B.toInt()
    h = h xor (h ushr 13)
    h *= 0xC2B2AE35.toInt()
    h = h xor (h ushr 16)
    return ((h ushr 8) and 0xFFFF) / 65535f
}
