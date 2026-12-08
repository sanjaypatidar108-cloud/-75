package com.example.domain.util

import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Provides SHA-256 salted MPIN hashing and AES-256-GCM authenticated encryption
 * for Dhanvarsha Local & Drive Vault backups.
 */
object CryptoVaultManager {

    private const val SALT_PREFIX = "DHANVARSHA_GOLDEN_V2_SALT_"
    private const val PBKDF2_ITERATIONS = 65536
    private const val KEY_LENGTH_BITS = 256
    private const val GCM_TAG_BITS = 128

    fun hashMpin(mpin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT_PREFIX + mpin).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyMpin(input: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return true
        return hashMpin(input) == storedHash
    }

    fun encryptAes256Gcm(plaintext: String, passphrase: String): String {
        val random = SecureRandom()
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }

        val keySpec = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val envelope = JSONObject().apply {
            put("format", "DHANVARSHA_AES256_GCM_V2")
            put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("payload", Base64.encodeToString(cipherBytes, Base64.NO_WRAP))
        }
        return envelope.toString(2)
    }

    fun isEncryptedEnvelope(rawContent: String): Boolean {
        return try {
            val obj = JSONObject(rawContent)
            obj.optString("format") == "DHANVARSHA_AES256_GCM_V2"
        } catch (_: Exception) {
            false
        }
    }

    fun decryptAes256Gcm(envelopeJson: String, passphrase: String): String {
        val obj = JSONObject(envelopeJson)
        val salt = Base64.decode(obj.getString("salt"), Base64.NO_WRAP)
        val iv = Base64.decode(obj.getString("iv"), Base64.NO_WRAP)
        val cipherBytes = Base64.decode(obj.getString("payload"), Base64.NO_WRAP)

        val keySpec = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, Charsets.UTF_8)
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val secret = factory.generateSecret(spec).encoded
        return SecretKeySpec(secret, "AES")
    }
}
