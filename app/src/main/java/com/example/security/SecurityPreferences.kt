package com.example.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.securityDataStore by preferencesDataStore(name = "bill_collect_security")

data class SecuritySettings(
    val isPinSet: Boolean = false,
    val biometricEnabled: Boolean = false,
    val autoLockMinutes: Int = 10,
    val isCustomAutoLock: Boolean = false,
    val darkTheme: Boolean = false
)

class SecurityPreferences(private val context: Context) {
    private object Keys {
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val AUTO_LOCK_MINUTES = intPreferencesKey("auto_lock_minutes")
        val IS_CUSTOM_AUTO_LOCK = booleanPreferencesKey("is_custom_auto_lock")
        val LAST_ACTIVE_AT = longPreferencesKey("last_active_at")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val settings: Flow<SecuritySettings> = context.securityDataStore.data.map { prefs ->
        val hash = prefs[Keys.PIN_HASH].orEmpty()
        SecuritySettings(
            isPinSet = hash.isNotEmpty(),
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            autoLockMinutes = (prefs[Keys.AUTO_LOCK_MINUTES] ?: 10).coerceAtLeast(1),
            isCustomAutoLock = prefs[Keys.IS_CUSTOM_AUTO_LOCK] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: false
        )
    }

    suspend fun savePin(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPin(pin, salt)
        context.securityDataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.securityDataStore.data.first()
        val salt = prefs[Keys.PIN_SALT].orEmpty()
        val expected = prefs[Keys.PIN_HASH].orEmpty()
        if (salt.isEmpty() || expected.isEmpty()) return false
        return MessageDigest.isEqual(
            hashPin(pin, salt).toByteArray(Charsets.UTF_8),
            expected.toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.securityDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setAutoLockMinutes(minutes: Int, isCustom: Boolean) {
        val safe = minutes.coerceIn(1, 1440)
        context.securityDataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_MINUTES] = safe
            prefs[Keys.IS_CUSTOM_AUTO_LOCK] = isCustom
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.securityDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun updateLastActive(timestampMillis: Long = System.currentTimeMillis()) {
        context.securityDataStore.edit { it[Keys.LAST_ACTIVE_AT] = timestampMillis }
    }

    suspend fun shouldAutoLockNow(): Boolean {
        val prefs = context.securityDataStore.data.first()
        if (prefs[Keys.PIN_HASH].isNullOrEmpty()) return false
        val lastActive = prefs[Keys.LAST_ACTIVE_AT] ?: return false
        val lockMinutes = (prefs[Keys.AUTO_LOCK_MINUTES] ?: 10).coerceAtLeast(1)
        val elapsedMs = System.currentTimeMillis() - lastActive
        return elapsedMs >= lockMinutes * 60_000L
    }

    suspend fun getAutoLockMinutesOnce(): Int {
        val prefs = context.securityDataStore.data.first()
        return (prefs[Keys.AUTO_LOCK_MINUTES] ?: 10).coerceAtLeast(1)
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val salted = "$salt:$pin:bill_collect_v1".toByteArray(Charsets.UTF_8)
        val bytes = digest.digest(salted)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
