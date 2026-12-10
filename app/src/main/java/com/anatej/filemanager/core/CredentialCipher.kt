package com.anatej.filemanager.core

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM encryption for remote passwords. The key is generated inside the
 * Android Keystore and is not exportable, so a copied SharedPreferences file (or
 * an unauthorised backup) cannot decrypt the stored credentials.
 */
object CredentialCipher {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "anatej.remote.credentials"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    private fun key(): SecretKey {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (store.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey?.let { return it }
        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    /** Returns a Base64 blob (IV + ciphertext), or null if the Keystore is unusable. */
    fun encrypt(plain: String): String? {
        if (plain.isEmpty()) return ""
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key()) }
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val blob = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, blob, 0, iv.size)
            System.arraycopy(encrypted, 0, blob, iv.size, encrypted.size)
            Base64.encodeToString(blob, Base64.NO_WRAP)
        }.getOrNull()
    }

    /** Returns the plaintext, or null when the blob is corrupt or the key is gone. */
    fun decrypt(blob: String): String? {
        if (blob.isEmpty()) return ""
        return runCatching {
            val raw = Base64.decode(blob, Base64.NO_WRAP)
            if (raw.size <= IV_BYTES) return null
            val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                init(
                    Cipher.DECRYPT_MODE,
                    key(),
                    GCMParameterSpec(TAG_BITS, raw.copyOfRange(0, IV_BYTES)),
                )
            }
            String(cipher.doFinal(raw.copyOfRange(IV_BYTES, raw.size)), Charsets.UTF_8)
        }.getOrNull()
    }
}
