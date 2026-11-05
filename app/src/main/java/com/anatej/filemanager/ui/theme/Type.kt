package com.anatej.filemanager.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AnatejTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 48.sp,
        lineHeight = 54.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.3).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 25.sp,
        lineHeight = 31.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 21.sp,
        lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.2.sp,
    ),
)

/** Applies a theme's display/body families and label spacing to the base scale. */
fun anatejTypography(spec: AnatejThemeSpec): Typography {
    val display = spec.type.displayFamily
    val body = spec.type.bodyFamily
    val weight = spec.type.displayWeight
    val labels = spec.type.labelSpacing
    return Typography(
        displayLarge = AnatejTypography.displayLarge.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        displayMedium = AnatejTypography.displayMedium.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        displaySmall = AnatejTypography.displaySmall.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        headlineLarge = AnatejTypography.headlineLarge.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        headlineMedium = AnatejTypography.headlineMedium.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        headlineSmall = AnatejTypography.headlineSmall.copy(
            fontFamily = display,
            fontWeight = weight,
        ),
        titleLarge = AnatejTypography.titleLarge.copy(fontFamily = body),
        titleMedium = AnatejTypography.titleMedium.copy(fontFamily = body),
        titleSmall = AnatejTypography.titleSmall.copy(fontFamily = body),
        bodyLarge = AnatejTypography.bodyLarge.copy(fontFamily = body),
        bodyMedium = AnatejTypography.bodyMedium.copy(fontFamily = body),
        bodySmall = AnatejTypography.bodySmall.copy(fontFamily = body),
        labelLarge = AnatejTypography.labelLarge.copy(
            fontFamily = body,
            letterSpacing = labels,
        ),
        labelMedium = AnatejTypography.labelMedium.copy(
            fontFamily = body,
            letterSpacing = labels,
        ),
        labelSmall = AnatejTypography.labelSmall.copy(
            fontFamily = body,
            letterSpacing = labels,
        ),
    )
}
