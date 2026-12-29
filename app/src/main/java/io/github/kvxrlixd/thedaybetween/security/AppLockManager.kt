package io.github.kvxrlixd.thedaybetween.security

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PinCheckResult { UNLOCKED, WRONG_PIN, LOCKED_OUT }

/** Local PIN lock with PBKDF2 hashing, progressive lockout, and background timeout. */
class AppLockManager(context: Context) {
    private val prefs = context.getSharedPreferences("day_between_lock", Context.MODE_PRIVATE)

    private val _isLockEnabled = MutableStateFlow(hasPinConfigured())
    val isLockEnabled: StateFlow<Boolean> = _isLockEnabled.asStateFlow()

    private val _isUnlocked = MutableStateFlow(!hasPinConfigured())
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _lockoutUntil = MutableStateFlow(prefs.getLong(KEY_LOCKOUT_UNTIL, 0L))
    val lockoutUntil: StateFlow<Long> = _lockoutUntil.asStateFlow()

    private val _failedAttempts = MutableStateFlow(prefs.getInt(KEY_FAILED_ATTEMPTS, 0))
    val failedAttempts: StateFlow<Int> = _failedAttempts.asStateFlow()

    private var backgroundedAtMs: Long = 0L

    fun hasPinConfigured(): Boolean =
        !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_HASH, null).isNullOrBlank()

    fun remainingLockoutSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val remaining = _lockoutUntil.value - nowMs
        return if (remaining > 0L) (remaining + 999L) / 1000L else 0L
    }

    fun setPin(newPin: String) {
        val hashed = PinCrypto.hash(newPin)
        prefs.edit()
            .putString(KEY_SALT, hashed.saltBase64)
            .putString(KEY_HASH, hashed.hashBase64)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L
        _isLockEnabled.value = true
        _isUnlocked.value = true
    }

    fun removePin() {
        prefs.edit()
            .remove(KEY_SALT)
            .remove(KEY_HASH)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        _failedAttempts.value = 0
        _lockoutUntil.value = 0L
        _isLockEnabled.value = false
        _isUnlocked.value = true
    }

    fun verifyAndUnlock(pin: String): PinCheckResult {
        val now = System.currentTimeMillis()
        if (_lockoutUntil.value > now) {
            return PinCheckResult.LOCKED_OUT
        }
        val salt = prefs.getString(KEY_SALT, null) ?: return PinCheckResult.UNLOCKED
        val hash = prefs.getString(KEY_HASH, null) ?: return PinCheckResult.UNLOCKED
        return if (PinCrypto.verify(pin, salt, hash)) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_UNTIL, 0L)
                .apply()
            _failedAttempts.value = 0
            _lockoutUntil.value = 0L
            backgroundedAtMs = 0L
            _isUnlocked.value = true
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

    fun verifyOnly(pin: String): Boolean {
        val salt = prefs.getString(KEY_SALT, null) ?: return false
        val hash = prefs.getString(KEY_HASH, null) ?: return false
        return PinCrypto.verify(pin, salt, hash)
    }

    fun lockNow() {
        if (!hasPinConfigured()) return
        _isUnlocked.value = false
    }

    fun onBackgrounded() {
        if (hasPinConfigured() && _isUnlocked.value) {
            backgroundedAtMs = System.currentTimeMillis()
        }
    }

    fun onForegrounded(timeoutSec: Int) {
        if (!hasPinConfigured()) {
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
        private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "pin_lockout_until"
    }
}
