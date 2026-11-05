package com.anatej.filemanager

import com.anatej.filemanager.core.FileCrypto
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.Random

class FileCryptoTest {

    private fun tempDir(): File = Files.createTempDirectory("anatej-crypto").toFile()

    @Test
    fun `sha256 matches the known vector`() {
        val file = File(tempDir(), "abc.txt")
        file.writeText("abc")
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            FileCrypto.sha256(file),
        )
    }

    @Test
    fun `encrypt and decrypt round trip preserves bytes`() {
        val directory = tempDir()
        val plain = File(directory, "photo.bin")
        val bytes = ByteArray(512 * 1024).also { Random(7).nextBytes(it) }
        plain.writeBytes(bytes)
        val encrypted = File(directory, "photo.bin.anatej")
        val decrypted = File(directory, "photo.out")

        assertTrue(FileCrypto.encrypt(plain, encrypted, "correct horse".toCharArray()).isSuccess)
        assertTrue(encrypted.length() > bytes.size)
        assertTrue(FileCrypto.isEncrypted(encrypted.name))
        assertTrue(FileCrypto.decrypt(encrypted, decrypted, "correct horse".toCharArray()).isSuccess)
        assertArrayEquals(bytes, decrypted.readBytes())
    }

    @Test
    fun `wrong password fails and removes output`() {
        val directory = tempDir()
        val plain = File(directory, "data.txt")
        plain.writeText("secret text")
        val encrypted = File(directory, "data.txt.anatej")
        val decrypted = File(directory, "data.out")

        assertTrue(FileCrypto.encrypt(plain, encrypted, "right password".toCharArray()).isSuccess)
        val result = FileCrypto.decrypt(encrypted, decrypted, "wrong password".toCharArray())
        assertTrue(result.isFailure)
        assertFalse(decrypted.exists())
    }

    @Test
    fun `tampered ciphertext is rejected`() {
        val directory = tempDir()
        val plain = File(directory, "data.txt")
        plain.writeText("secret text")
        val encrypted = File(directory, "data.txt.anatej")
        assertTrue(FileCrypto.encrypt(plain, encrypted, "password123".toCharArray()).isSuccess)

        val bytes = encrypted.readBytes()
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x01).toByte()
        encrypted.writeBytes(bytes)
        val decrypted = File(directory, "data.out")
        assertTrue(FileCrypto.decrypt(encrypted, decrypted, "password123".toCharArray()).isFailure)
        assertFalse(decrypted.exists())
    }

    @Test
    fun `short passwords are rejected`() {
        val directory = tempDir()
        val plain = File(directory, "a.txt")
        plain.writeText("x")
        val encrypted = File(directory, "a.anatej")
        assertTrue(FileCrypto.encrypt(plain, encrypted, "123".toCharArray()).isFailure)
    }
}
