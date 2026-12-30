package io.github.kvxrlixd.thedaybetween.security

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LockType { PIN, PASSWORD }

enum class PinCheckResult { UNLOCKED, WRONG_PIN, LOCKED_OUT }

/** Local lock with PBKDF2 hashing, custom-length PIN or password, biometric toggle, and progressive lockout. */
class AppLockManager(context: Context) {
    private val prefs = context.getSharedPreferences("day_between_lock", Context.MODE_PRIVATE)

    private val _isLockEnabled = MutableStateFlow(hasSecretConfigured())
    val isLockEnabled: StateFlow<Boolean> = _isLockEnabled.asStateFlow()

    private val _lockType = MutableStateFlow(loadLockType())
    val lockType: StateFlow<LockType> = _lockType.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC, false))
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _isUnlocked = MutableStateFlow(!hasSecretConfigured())
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _lockoutUntil = MutableStateFlow(prefs.getLong(KEY_LOCKOUT_UNTIL, 0L))
    val lockoutUntil: StateFlow<Long> = _lockoutUntil.asStateFlow()

    private val _failedAttempts = MutableStateFlow(prefs.getInt(KEY_FAILED_ATTEMPTS, 0))
    val failedAttempts: StateFlow<Int> = _failedAttempts.asStateFlow()

    private var backgroundedAtMs: Long = 0L

    private fun loadLockType(): LockType {
        val name = prefs.getString(KEY_LOCK_TYPE, LockType.PIN.name)
        return LockType.entries.firstOrNull { it.name == name } ?: LockType.PIN
    }

    fun hasSecretConfigured(): Boolean =
        !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_HASH, null).isNullOrBlank()

    fun remainingLockoutSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val remaining = _lockoutUntil.value - nowMs
        return if (remaining > 0L) (remaining + 999L) / 1000L else 0L
    }

    fun setSecret(newSecret: String, type: LockType) {
        val hashed = PinCrypto.hash(newSecret)
        prefs.edit()
            .putString(KEY_SALT, hashed.saltBase64)
            .putString(KEY_HASH, hashed.hashBase64)
            .putString(KEY_LOCK_TYPE, type.name)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        _lockType.value = type
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L
        _isLockEnabled.value = true
        _isUnlocked.value = true
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
        _biometricEnabled.value = enabled
    }

    fun removeLock() {
        prefs.edit()
            .remove(KEY_SALT)
            .remove(KEY_HASH)
            .remove(KEY_LOCK_TYPE)
            .putBoolean(KEY_BIOMETRIC, false)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        _lockType.value = LockType.PIN
        _biometricEnabled.value = false
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L
        _isLockEnabled.value = false
        _isUnlocked.value = true
    }

    fun unlockViaBiometric() {
        prefs.edit()
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L
        backgroundedAtMs = 0L
        _isUnlocked.value = true
    }

    fun verifyAndUnlock(secret: String): PinCheckResult {
        val now = System.currentTimeMillis()
        if (_lockoutUntil.value > now) {
            return PinCheckResult.LOCKED_OUT
        }
        val salt = prefs.getString(KEY_SALT, null) ?: return PinCheckResult.UNLOCKED
        val hash = prefs.getString(KEY_HASH, null) ?: return PinCheckResult.UNLOCKED
        return if (PinCrypto.verify(secret, salt, hash)) {
            unlockViaBiometric()
            PinCheckResult.UNLOCKED
        } else {
            val attempts = _failedAttempts.value + 1
            val lockMs = PinCrypto.lockoutDurationMs(attempts)
            val until = if (lockMs > 0L) now + lockMs else 0L
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, attempts)
                .putLong(KEY_LOCKOUT_UNTIL, until)
                .apply()
            _failedAttempts.value = attempts
            _lockoutUntil.value = until
            if (until > 0L) PinCheckResult.LOCKED_OUT else PinCheckResult.WRONG_PIN
        }
    }

    fun lockNow() {
        if (!hasSecretConfigured()) return
        _isUnlocked.value = false
    }

    fun onBackgrounded() {
        if (hasSecretConfigured() && _isUnlocked.value) {
            backgroundedAtMs = System.currentTimeMillis()
        }
    }

    fun onForegrounded(timeoutSec: Int) {
        if (!hasSecretConfigured()) {
            _isUnlocked.value = true
            return
        }
        val bgAt = backgroundedAtMs
        backgroundedAtMs = 0L
        if (bgAt <= 0L) return
        val elapsedSec = (System.currentTimeMillis() - bgAt) / 1000L
        if (timeoutSec == 0 || elapsedSec >= timeoutSec) {
            _isUnlocked.value = false
        }
    }

    companion object {
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_LOCK_TYPE = "lock_type"
        private const val KEY_BIOMETRIC = "biometric_enabled"
        private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "pin_lockout_until"
    }
}
