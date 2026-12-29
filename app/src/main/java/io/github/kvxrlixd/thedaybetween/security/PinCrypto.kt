package io.github.kvxrlixd.thedaybetween.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** PBKDF2WithHmacSHA256 PIN hashing with per-user salt and constant-time check. */
object PinCrypto {
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    data class HashedPin(val saltBase64: String, val hashBase64: String)

    fun hash(pin: String): HashedPin {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val chars = pin.toCharArray()
        return try {
            val digest = derive(chars, salt)
            HashedPin(
                saltBase64 = Base64.getEncoder().encodeToString(salt),
                hashBase64 = Base64.getEncoder().encodeToString(digest),
            )
        } finally {
            Arrays.fill(chars, '0')
        }
    }

    fun verify(pin: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val salt = runCatching { Base64.getDecoder().decode(saltBase64) }.getOrNull() ?: return false
        val expected = runCatching { Base64.getDecoder().decode(expectedHashBase64) }.getOrNull() ?: return false
        val chars = pin.toCharArray()
        return try {
            val actual = derive(chars, salt)
            MessageDigest.isEqual(actual, expected)
        } finally {
            Arrays.fill(chars, '0')
        }
    }

    /** Progressive lockout matching InvisVault: 3 fails -> 30s, 5 -> 5m, 10+ -> 1h. */
    fun lockoutDurationMs(failedAttempts: Int): Long = when {
        failedAttempts >= 10 -> 3_600_000L
        failedAttempts >= 5 -> 300_000L
        failedAttempts >= 3 -> 30_000L
        else -> 0L
    }

    private fun derive(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
