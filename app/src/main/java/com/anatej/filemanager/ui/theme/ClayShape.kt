package com.anatej.filemanager.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

/**
 * Large, soft corner language for clay, driven by [ClaySpec]'s radius scale.
 * Even the smallest shape keeps a generous radius so controls never read as
 * flat rectangles.
 */
val ClayShapes = Shapes(
    extraSmall = RoundedCornerShape(ClaySpec.Default.cornerSmall),
    small = RoundedCornerShape(ClaySpec.Default.cornerSmall),
    medium = RoundedCornerShape(ClaySpec.Default.cornerMedium),
    large = RoundedCornerShape(ClaySpec.Default.cornerLarge),
    extraLarge = RoundedCornerShape(ClaySpec.Default.cornerExtraLarge),
)
