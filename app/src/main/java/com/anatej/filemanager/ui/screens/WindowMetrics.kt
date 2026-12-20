package com.anatej.filemanager.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun windowWidth(): Dp {
    val width = LocalWindowInfo.current.containerSize.width
    return with(LocalDensity.current) { width.toDp() }
}

@Composable
internal fun fileGridColumns(): Int {
    val width = windowWidth()
    return when {
        width >= 1000.dp -> 5
        width >= 840.dp -> 4
        width >= 600.dp -> 3
        else -> 2
    }
}
