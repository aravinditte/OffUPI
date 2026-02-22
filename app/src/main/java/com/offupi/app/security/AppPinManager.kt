package com.offupi.app.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

/**
 * App PIN manager using EncryptedSharedPreferences.
 * PIN is stored as a salted SHA-256 hash — never in plaintext.
 */
class AppPinManager(context: Context) {

    private val prefs: SharedPreferences
    private val SALT = "offupi_pin_salt_v1"
    private val KEY_PIN_HASH = "pin_hash"
    private val KEY_SETUP_DONE = "setup_done"
    private val KEY_FAIL_COUNT = "fail_count"
    private val KEY_LOCKOUT_UNTIL = "lockout_until"
    private val MAX_ATTEMPTS = 5
    private val LOCKOUT_DURATION_MS = 30_000L

    init {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        prefs = EncryptedSharedPreferences.create(
            context,
            "offupi_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    val isSetupComplete: Boolean
        get() = prefs.getBoolean(KEY_SETUP_DONE, false)

    fun setPin(pin: String) {
        val hash = hashPin(pin)
        prefs.edit()
            .putString(KEY_PIN_HASH, hash)
            .putBoolean(KEY_SETUP_DONE, true)
            .putInt(KEY_FAIL_COUNT, 0)
            .apply()
    }

    sealed class VerifyResult {
        data object Success : VerifyResult()
        data class Failed(val attemptsRemaining: Int) : VerifyResult()
        data class LockedOut(val remainingMs: Long) : VerifyResult()
    }

    fun verifyPin(pin: String): VerifyResult {
        // Check lockout
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL, 0)
        if (lockoutUntil > System.currentTimeMillis()) {
            return VerifyResult.LockedOut(lockoutUntil - System.currentTimeMillis())
        }

        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return VerifyResult.Failed(0)
        val hash = hashPin(pin)

        return if (hash == stored) {
            // Reset fail counter on success
            prefs.edit().putInt(KEY_FAIL_COUNT, 0).apply()
            VerifyResult.Success
        } else {
            val failCount = prefs.getInt(KEY_FAIL_COUNT, 0) + 1
            prefs.edit().putInt(KEY_FAIL_COUNT, failCount).apply()

            if (failCount >= MAX_ATTEMPTS) {
                // Lock out
                prefs.edit()
                    .putLong(KEY_LOCKOUT_UNTIL, System.currentTimeMillis() + LOCKOUT_DURATION_MS)
                    .putInt(KEY_FAIL_COUNT, 0)
                    .apply()
                VerifyResult.LockedOut(LOCKOUT_DURATION_MS)
            } else {
                VerifyResult.Failed(MAX_ATTEMPTS - failCount)
            }
        }
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        return if (verifyPin(oldPin) == VerifyResult.Success) {
            setPin(newPin)
            true
        } else false
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }

    private fun hashPin(pin: String): String {
        val input = "$SALT:$pin"
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
