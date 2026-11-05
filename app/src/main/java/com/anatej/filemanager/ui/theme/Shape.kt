package com.anatej.filemanager.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

/**
 * Material shapes for a theme. Cyberpunk chamfers every corner, terminal themes
 * stay nearly square, and the softer themes keep rounded chrome.
 */
fun anatejShapes(spec: AnatejThemeSpec): Shapes {
    val sizes = spec.shape
    return if (spec.cornerStyle == CornerStyle.CUT) {
        Shapes(
            extraSmall = CutCornerShape(sizes.extraSmall),
            small = CutCornerShape(sizes.small),
            medium = CutCornerShape(sizes.medium),
            large = CutCornerShape(sizes.large),
            extraLarge = CutCornerShape(sizes.extraLarge),
        )
    } else {
        Shapes(
            extraSmall = RoundedCornerShape(sizes.extraSmall),
            small = RoundedCornerShape(sizes.small),
            medium = RoundedCornerShape(sizes.medium),
            large = RoundedCornerShape(sizes.large),
            extraLarge = RoundedCornerShape(sizes.extraLarge),
        )
    }
}
