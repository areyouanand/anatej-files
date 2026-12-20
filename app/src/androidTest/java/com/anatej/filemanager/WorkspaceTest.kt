package com.anatej.filemanager

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.anatej.filemanager.core.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.UUID

class WorkspaceTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val vm get() = ViewModelProvider(rule.activity)[FileManagerViewModel::class.java]

    @Test
    fun queuedTransferAndUndoUseExactTargets() {
        val root = File(rule.activity.cacheDir, "queue-" + UUID.randomUUID()).apply { mkdirs() }
        val folder = File(root, "destination").apply { mkdirs() }
        val first = File(root, "first.txt").apply { writeText("copy") }
        val second = File(root, "second.txt").apply { writeText("move") }
        val repo = FileRepository(rule.activity.application)
        val model = rule.runOnIdle { vm }
        val before = model.currentRoot()
        val side = model.activePaneSecondary
        try {
            rule.runOnIdle {
                model.openLocation(Location.Local(folder.path), side)
                model.setClipboard(listOf(repo.entryFor(first)), false)
                model.paste(side)
                model.togglePause()
                model.setClipboard(listOf(repo.entryFor(second)), true)
                model.paste(side)
                assertTrue(model.paused)
                assertEquals(1, model.pendingTransfers.size)
                assertEquals(2, model.clips.size)
                model.togglePause()
            }
            rule.waitUntil(20000) { model.operation == null && model.pendingTransfers.isEmpty() }
            assertEquals("copy", File(folder, first.name).readText())
            assertEquals("move", File(folder, second.name).readText())
            assertFalse(second.exists())
            rule.runOnIdle { model.undo(listOf(model.undoItems.first())) }
            rule.waitUntil(10000) { model.operation == null }
            assertEquals("move", second.readText())
            assertFalse(File(folder, second.name).exists())
            rule.runOnIdle { model.rename(repo.entryFor(first), "changed.txt", side) }
            rule.waitUntil(10000) { model.undoItems.any { it.change?.current?.name == "changed.txt" } }
            rule.runOnIdle { model.undo(listOf(model.undoItems.first())) }
            rule.waitUntil(10000) { model.operation == null }
            assertEquals("copy", first.readText())
        } finally {
            rule.runOnIdle {
                if (model.paused) model.togglePause()
                if (before != null) model.openLocation(before, side)
            }
            if (model.operation == null) root.deleteRecursively()
        }
    }

    @Test
    fun dockAndRowsKeepBoundsWhileSelectingAndCopying() {
        val model = rule.runOnIdle { vm }
        val before = model.currentRoot()
        val side = model.activePaneSecondary
        val root = File(rule.activity.cacheDir, "bounds-" + UUID.randomUUID()).apply { mkdirs() }
        val file = File(root, "sample.txt").apply { writeText("test") }
        try {
            rule.runOnIdle { model.openLocation(Location.Local(root.path), side) }
            rule.waitUntil(10000) { model.pane(side).entries.any { it.name == file.name } }
            val row = rule.onNodeWithText(file.name)
            val dock = rule.onNodeWithContentDescription("Files")
            rule.waitForIdle()
            val rowBounds = row.getUnclippedBoundsInRoot()
            val dockBounds = dock.getUnclippedBoundsInRoot()
            row.performTouchInput { longClick(durationMillis = 680) }
            rule.onNodeWithContentDescription("Copy").assertIsDisplayed()
            assertEquals(rowBounds, row.getUnclippedBoundsInRoot())
            assertEquals(dockBounds, dock.getUnclippedBoundsInRoot())
            rule.onNodeWithContentDescription("Copy").performClick()
            rule.onNodeWithContentDescription("Paste").assertIsDisplayed()
            assertEquals(dockBounds, dock.getUnclippedBoundsInRoot())
            assertEquals(rowBounds, rule.onAllNodesWithText(file.name).onLast().getUnclippedBoundsInRoot())
        } finally {
            rule.runOnIdle {
                model.clearClipboard()
                if (before != null) model.openLocation(before, side)
            }
            root.deleteRecursively()
        }
    }

    @Test
    fun pinchAndSortPersistOnlyForTheCurrentFolder() {
        val model = rule.runOnIdle { vm }
        val before = model.currentRoot()
        val side = model.activePaneSecondary
        val root = File(rule.activity.cacheDir, "pinch-" + UUID.randomUUID()).apply { mkdirs() }
        val location = Location.Local(root.path)
        File(root, "sample.txt").writeText("test")
        try {
            rule.runOnIdle {
                model.openLocation(location, side)
                model.folderGrid(false, side)
            }
            rule.waitUntil(10000) { model.pane(side).entries.size == 1 }
            rule.onRoot().performTouchInput {
                val centerPoint = center
                val gap = width * .1f
                down(0, centerPoint.copy(x = centerPoint.x - gap))
                down(1, centerPoint.copy(x = centerPoint.x + gap))
                repeat(6) { i ->
                    updatePointerTo(0, centerPoint.copy(x = centerPoint.x - gap * (1.25f + i * .22f)))
                    updatePointerTo(1, centerPoint.copy(x = centerPoint.x + gap * (1.25f + i * .22f)))
                    move()
                }
                up(0)
                up(1)
            }
            rule.waitUntil(5000) { model.gridFor(location) }
            rule.runOnIdle {
                model.setSort(SortSpec(SortMode.DATE, false))
                val reloaded = Workspace(rule.activity.application)
                assertEquals(FolderView(true, SortSpec(SortMode.DATE, false)), reloaded.view(location))
                assertNull(reloaded.view(Location.Local(root.path + "/other")))
            }
        } finally {
            rule.runOnIdle {
                model.workspace.resetView(location)
                if (before != null) model.openLocation(before, side)
            }
            root.deleteRecursively()
        }
    }

    @Test
    fun undoDoesNotReplaceFilesOrRevertEditedData() {
        val root = File(rule.activity.cacheDir, "guard-" + UUID.randomUUID()).apply { mkdirs() }
        try {
            val original = File(root, "original")
            val current = File(root, "destination").apply { writeText("saved") }
            val change = requireNotNull(LocalChange.capture(original, current))
            original.writeText("other")
            assertFalse(change.restore())
            assertEquals("other", original.readText())
            original.delete()
            current.appendText(" later")
            assertFalse(change.restore())
            assertEquals("saved later", current.readText())
        } finally {
            root.deleteRecursively()
        }
    }
}
