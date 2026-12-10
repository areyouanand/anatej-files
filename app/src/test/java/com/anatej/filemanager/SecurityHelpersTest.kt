package com.anatej.filemanager

import com.anatej.filemanager.core.PinningHostKeyVerifier
import com.anatej.filemanager.core.isValidEntryName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator

class SecurityHelpersTest {

    @Test
    fun entryNames_reject_paths_and_dot_entries() {
        assertTrue(isValidEntryName("Notes.txt"))
        assertTrue(isValidEntryName(".hidden"))
        assertFalse(isValidEntryName(""))
        assertFalse(isValidEntryName(" "))
        assertFalse(isValidEntryName("."))
        assertFalse(isValidEntryName(".."))
        assertFalse(isValidEntryName("../secret"))
        assertFalse(isValidEntryName("a/b"))
        assertFalse(isValidEntryName("a\\b"))
        assertFalse(isValidEntryName("bad\nname"))
    }

    @Test
    fun hostKeyFingerprint_is_stable_and_prefixed() {
        val key = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair().public
        val first = PinningHostKeyVerifier.fingerprint(key)
        val second = PinningHostKeyVerifier.fingerprint(key)
        assertTrue(first.startsWith("SHA256:"))
        assertEquals(first, second)
        assertFalse(first.contains("\n"))
    }
}
