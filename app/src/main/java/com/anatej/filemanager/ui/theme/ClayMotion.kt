package com.anatej.filemanager.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Motion tokens for clay surfaces. Springs are deliberately soft: controls
 * settle with a little squash instead of snapping like a flat material button.
 */
@Immutable
data class ClayMotion(
    /** Button / card press-in spring. */
    val pressSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.55f,
        stiffness = Spring.StiffnessMediumLow,
    ),
    /** Gentle settle used by expanding surfaces and shared transitions. */
    val settleSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessLow,
    ),
    /** A touch more energy for entrances. */
    val enterSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.70f,
        stiffness = Spring.StiffnessMedium,
    ),
    /** One full sweep of [clayShimmer]. */
    val shimmerDurationMillis: Int = 1600,
) {
    companion object {
        val Default: ClayMotion = ClayMotion()
    }
}

/** Active clay motion tokens. */
val LocalClayMotion = staticCompositionLocalOf { ClayMotion.Default }

/**
 * True when the user or the device asks for reduced motion. Clay defaults and
 * all clay motion helpers collapse to snap/static behaviour when this is set.
 */
val LocalClayReducedMotion = staticCompositionLocalOf { false }

/**
 * Scale [this] down while [pressed] is true using the active clay spring.
 *
 * Honours [LocalClayReducedMotion]: the value jumps straight to its target and
 * no spring animation is started when motion is reduced.
 */
fun Modifier.clayPressScale(
    pressed: Boolean,
    pressedScale: Float = 0.97f,
    motion: ClayMotion? = null,
    reducedMotion: Boolean? = null,
): Modifier = composed {
    val resolvedMotion = motion ?: LocalClayMotion.current
    val reduced = reducedMotion ?: LocalClayReducedMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) pressedScale else 1f,
        animationSpec = if (reduced) snap() else resolvedMotion.pressSpring,
        label = "clayPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * A slow highlight that sweeps across a loading clay surface. Apply it after the
 * background/border and before content padding.
 *
 * @param active set false to remove the effect entirely.
 * @param shape clipping shape for the highlight; use the same shape as the host.
 * @param color the sheen colour; defaults to a near-white clay highlight.
 */
fun Modifier.clayShimmer(
    active: Boolean = true,
    shape: Shape = RoundedCornerShape(ClaySpec.Default.cornerMedium),
    color: Color? = null,
): Modifier = composed {
    if (!active) return@composed this

    val shimmerColor = color ?: LocalClayPalette.current.surfaceRaised
    val reduced = LocalClayReducedMotion.current

    if (reduced) {
        return@composed clip(shape).drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        shimmerColor.copy(alpha = 0.18f),
                        Color.Transparent,
                    ),
                    start = Offset(size.width * 0.10f, 0f),
                    end = Offset(size.width * 0.55f, size.height),
                ),
            )
        }
    }

    val duration = LocalClayMotion.current.shimmerDurationMillis
    val transition = rememberInfiniteTransition(label = "clayShimmer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "clayShimmerPhase",
    )

    clip(shape).drawWithContent {
        drawContent()
        val band = size.width * 0.35f
        val center = -band + (size.width + band * 2f) * phase
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    shimmerColor.copy(alpha = 0.30f),
                    Color.Transparent,
                ),
                start = Offset(center - band, 0f),
                end = Offset(center + band, size.height),
            ),
        )
    }
}

/** Convenience for components that already own an interaction source. */
@Composable
fun rememberClayPressScale(
    pressed: Boolean,
    pressedScale: Float = 0.97f,
): Float {
    val reduced = LocalClayReducedMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) pressedScale else 1f,
        animationSpec = if (reduced) snap() else LocalClayMotion.current.pressSpring,
        label = "clayPressScale",
    )
    return scale
}
