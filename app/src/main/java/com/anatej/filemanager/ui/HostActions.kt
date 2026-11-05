package com.anatej.filemanager.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** Activity-owned actions that need an ActivityResult launcher. */
data class HostActions(
    val requestStorageAccess: () -> Unit = {},
    val pickCloudFolder: () -> Unit = {},
    val pickOpenFile: () -> Unit = {},
)

val LocalHostActions = staticCompositionLocalOf { HostActions() }
