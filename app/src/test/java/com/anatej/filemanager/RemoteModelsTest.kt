package com.anatej.filemanager

import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.normalizeRemotePath
import com.anatej.filemanager.core.remoteChildPath
import com.anatej.filemanager.core.remoteName
import com.anatej.filemanager.core.remoteParentPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteModelsTest {

    @Test
    fun `remote paths are normalised`() {
        assertEquals("/", normalizeRemotePath(""))
        assertEquals("/", normalizeRemotePath("/"))
        assertEquals("/home/user", normalizeRemotePath("home/user/"))
        assertEquals("/home/user", normalizeRemotePath("/home/user"))
        assertEquals("/a/b", normalizeRemotePath("//a//b//"))
    }

    @Test
    fun `child and parent helpers build predictable paths`() {
        assertEquals("/folder", remoteChildPath("/", "folder"))
        assertEquals("/a/b", remoteChildPath("/a", "b"))
        assertEquals("/a", remoteParentPath("/a/b"))
        assertEquals("/", remoteParentPath("/a"))
        assertNull(remoteParentPath("/"))
    }

    @Test
    fun `remote names handle root and nested paths`() {
        assertEquals("", remoteName("/"))
        assertEquals("file.txt", remoteName("/a/b/file.txt"))
        assertEquals("b", remoteName("/a/b/"))
    }

    @Test
    fun `remote location key round trips`() {
        val location = Location.Remote("profile-id", "/media/movies")
        val restored = Location.fromKey(location.key) as Location.Remote
        assertEquals("profile-id", restored.profileId)
        assertEquals("/media/movies", restored.path)
        assertEquals("movies", restored.label)
    }

    @Test
    fun `root remote location has a readable label`() {
        assertEquals("Remote", Location.Remote("id", "/").label)
    }
}
