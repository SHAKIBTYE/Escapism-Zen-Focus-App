package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "escapism_prefs")

data class EscapismSettings(
    val onboardingComplete: Boolean = false,
    val username: String = "",
    val pinHash: String? = null,
    val pinHint: String = "",
    val soundType: String = "urgent", // urgent, schoolbell, digital, rooster, drum, gentle, nature
    val vibrationEnabled: Boolean = true,
    val customQuotes: Set<String> = emptySet(),
    val emergencyAppPackages: Set<String> = AppCatalog.getDefaultEmergencyPackages(),
    val blockedAppPackages: Set<String> = AppCatalog.getDefaultBlockedPackages(),
    val deviceAdminEnabled: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val emergencyWindowsUsedThisWeek: Int = 0,
    val lockTaskModeEnabled: Boolean = true,
    val zeroNotificationsPolicy: Boolean = false,
    val emergencyRepeatCallerBypass: Boolean = true,
    val intentFrictionEnabled: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_ONBOARDING_COMPLETE = booleanPreferencesKey("onboardingComplete")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_PIN_HASH = stringPreferencesKey("pinHash")
        val KEY_PIN_HINT = stringPreferencesKey("pinHint")
        val KEY_SOUND_TYPE = stringPreferencesKey("soundType")
        val KEY_VIBRATION_ENABLED = booleanPreferencesKey("vibrationEnabled")
        val KEY_CUSTOM_QUOTES = stringSetPreferencesKey("customQuotes")
        val KEY_EMERGENCY_PACKAGES = stringSetPreferencesKey("emergencyAppPackages")
        val KEY_BLOCKED_PACKAGES = stringSetPreferencesKey("blockedAppPackages")
        val KEY_DEVICE_ADMIN_ENABLED = booleanPreferencesKey("deviceAdminEnabled")
        val KEY_ACCESSIBILITY_ENABLED = booleanPreferencesKey("accessibilityEnabled")
        val KEY_EMERGENCY_WINDOWS_USED = intPreferencesKey("emergencyWindowsUsedThisWeek")
        val KEY_LOCK_TASK_MODE_ENABLED = booleanPreferencesKey("lockTaskModeEnabled")
        val KEY_ZERO_NOTIFICATIONS_POLICY = booleanPreferencesKey("zeroNotificationsPolicy")
        val KEY_EMERGENCY_REPEAT_CALLER_BYPASS = booleanPreferencesKey("emergencyRepeatCallerBypass")
        val KEY_INTENT_FRICTION_ENABLED = booleanPreferencesKey("intentFrictionEnabled")
    }

    val settingsFlow: Flow<EscapismSettings> = dataStore.data.map { prefs ->
        EscapismSettings(
            onboardingComplete = prefs[KEY_ONBOARDING_COMPLETE] ?: false,
            username = prefs[KEY_USERNAME] ?: "",
            pinHash = prefs[KEY_PIN_HASH],
            pinHint = prefs[KEY_PIN_HINT] ?: "",
            soundType = prefs[KEY_SOUND_TYPE] ?: "urgent",
            vibrationEnabled = prefs[KEY_VIBRATION_ENABLED] ?: true,
            customQuotes = prefs[KEY_CUSTOM_QUOTES] ?: emptySet(),
            emergencyAppPackages = prefs[KEY_EMERGENCY_PACKAGES] ?: AppCatalog.getDefaultEmergencyPackages(),
            blockedAppPackages = prefs[KEY_BLOCKED_PACKAGES] ?: AppCatalog.getDefaultBlockedPackages(),
            deviceAdminEnabled = prefs[KEY_DEVICE_ADMIN_ENABLED] ?: false,
            accessibilityEnabled = prefs[KEY_ACCESSIBILITY_ENABLED] ?: false,
            emergencyWindowsUsedThisWeek = prefs[KEY_EMERGENCY_WINDOWS_USED] ?: 0,
            lockTaskModeEnabled = prefs[KEY_LOCK_TASK_MODE_ENABLED] ?: true,
            zeroNotificationsPolicy = prefs[KEY_ZERO_NOTIFICATIONS_POLICY] ?: false,
            emergencyRepeatCallerBypass = prefs[KEY_EMERGENCY_REPEAT_CALLER_BYPASS] ?: true,
            intentFrictionEnabled = prefs[KEY_INTENT_FRICTION_ENABLED] ?: false
        )
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setUsername(name: String) {
        dataStore.edit { it[KEY_USERNAME] = name }
    }

    suspend fun setPin(pin: String, hint: String) {
        val hash = hashPin(pin)
        dataStore.edit {
            it[KEY_PIN_HASH] = hash
            it[KEY_PIN_HINT] = hint
        }
    }

    suspend fun setSoundType(sound: String) {
        dataStore.edit { it[KEY_SOUND_TYPE] = sound }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_VIBRATION_ENABLED] = enabled }
    }

    suspend fun addCustomQuote(quote: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_CUSTOM_QUOTES] ?: emptySet()
            prefs[KEY_CUSTOM_QUOTES] = current + quote
        }
    }

    suspend fun deleteCustomQuote(quote: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_CUSTOM_QUOTES] ?: emptySet()
            prefs[KEY_CUSTOM_QUOTES] = current - quote
        }
    }

    suspend fun setEmergencyPackages(packages: Set<String>) {
        dataStore.edit { it[KEY_EMERGENCY_PACKAGES] = packages }
    }

    suspend fun setBlockedPackages(packages: Set<String>) {
        dataStore.edit { it[KEY_BLOCKED_PACKAGES] = packages }
    }

    suspend fun setDeviceAdminEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_DEVICE_ADMIN_ENABLED] = enabled }
    }

    suspend fun setAccessibilityEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ACCESSIBILITY_ENABLED] = enabled }
    }

    suspend fun incrementEmergencyWindowsUsedThisWeek() {
        dataStore.edit { prefs ->
            val current = prefs[KEY_EMERGENCY_WINDOWS_USED] ?: 0
            prefs[KEY_EMERGENCY_WINDOWS_USED] = current + 1
        }
    }

    suspend fun resetEmergencyWindowsUsedThisWeek() {
        dataStore.edit { it[KEY_EMERGENCY_WINDOWS_USED] = 0 }
    }

    suspend fun setLockTaskModeEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_LOCK_TASK_MODE_ENABLED] = enabled }
    }

    suspend fun setZeroNotificationsPolicy(enabled: Boolean) {
        dataStore.edit { it[KEY_ZERO_NOTIFICATIONS_POLICY] = enabled }
    }

    suspend fun setEmergencyRepeatCallerBypass(enabled: Boolean) {
        dataStore.edit { it[KEY_EMERGENCY_REPEAT_CALLER_BYPASS] = enabled }
    }

    suspend fun setIntentFrictionEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_INTENT_FRICTION_ENABLED] = enabled }
    }

    fun hashPin(pin: String): String {
        var h = 0
        for (c in pin) {
            h = (h shl 5) - h + c.code
            h = h and Int.MAX_VALUE
        }
        return "h" + h.toString(36)
    }

    fun verifyPin(pin: String, storedHash: String?): Boolean {
        if (storedHash == null) return false
        return hashPin(pin) == storedHash
    }
}
