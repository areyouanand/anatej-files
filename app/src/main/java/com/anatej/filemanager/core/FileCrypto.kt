package com.anatej.filemanager.core

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Standalone file encryption with AES-256-GCM and PBKDF2-HMAC-SHA256.
 *
 * File layout (`ANATEJF1` magic):
 * magic 8 · salt 16 · nonce 12 · iterations 4 (big-endian) · ciphertext
 *
 * The header is authenticated implicitly because the GCM tag covers all bytes
 * after the nonce. A wrong password fails the tag check and the output file is
 * removed.
 */
object FileCrypto {

    const val EXTENSION = "anatej"
    private val MAGIC = "ANATEJF1".toByteArray(Charsets.US_ASCII)
    private const val SALT_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128

    fun isEncrypted(name: String): Boolean =
        name.endsWith(".$EXTENSION", ignoreCase = true)

    fun encrypt(
        input: File,
        output: File,
        password: CharArray,
        onProgress: (Long) -> Unit = {},
    ): Result<Unit> = runCatching {
        require(password.size >= 6) { "Use a password of at least 6 characters" }
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val nonce = ByteArray(NONCE_BYTES).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(password, salt, ITERATIONS)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(key, "AES"),
                GCMParameterSpec(TAG_BITS, nonce),
            )
        }
        output.outputStream().use { raw ->
            DataOutputStream(raw).use { data ->
                data.write(MAGIC)
                data.write(salt)
                data.write(nonce)
                data.writeInt(ITERATIONS)
                CipherOutputStream(data, cipher).use { encrypted ->
                    input.inputStream().use { plain ->
                        val buffer = ByteArray(128 * 1024)
                        var total = 0L
                        while (true) {
                            val read = plain.read(buffer)
                            if (read <= 0) break
                            encrypted.write(buffer, 0, read)
                            total += read
                            onProgress(total)
                        }
                    }
                }
            }
        }
        key.fill(0)
    }

    fun decrypt(
        input: File,
        output: File,
        password: CharArray,
        onProgress: (Long) -> Unit = {},
    ): Result<Unit> = runCatching {
        var completed = false
        try {
            DataInputStream(input.inputStream()).use { data ->
                val magic = ByteArray(MAGIC.size)
                data.readFully(magic)
                require(magic.contentEquals(MAGIC)) { "Not an Anatej encrypted file" }
                val salt = ByteArray(SALT_BYTES).also { data.readFully(it) }
                val nonce = ByteArray(NONCE_BYTES).also { data.readFully(it) }
                val iterations = data.readInt()
                require(iterations in 10_000..2_000_000) { "Unsupported key parameters" }
                val key = deriveKey(password, salt, iterations)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                    init(
                        Cipher.DECRYPT_MODE,
                        SecretKeySpec(key, "AES"),
                        GCMParameterSpec(TAG_BITS, nonce),
                    )
                }
                output.outputStream().use { plain ->
                    CipherInputStream(data, cipher).use { decrypted ->
                        val buffer = ByteArray(128 * 1024)
                        var total = 0L
                        while (true) {
                            val read = decrypted.read(buffer)
                            if (read <= 0) break
                            plain.write(buffer, 0, read)
                            total += read
                            onProgress(total)
                        }
                    }
                }
                key.fill(0)
            }
            completed = true
        } finally {
            if (!completed) output.delete()
        }
    }

    fun sha256(input: File, onProgress: (Long) -> Unit = {}): String {
        val digest = MessageDigest.getInstance("SHA-256")
        input.inputStream().use { stream ->
            val buffer = ByteArray(128 * 1024)
            var total = 0L
            while (true) {
                val read = stream.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
                total += read
                onProgress(total)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }
}
