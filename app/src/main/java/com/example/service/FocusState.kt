package com.example.service

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicReference

data class FocusSession(
    val taskId: String,
    val taskTitle: String,
    val totalDurationMin: Int,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    var remainingSeconds: Long,
    val emergencyApps: Set<String>,
    val blockedApps: Set<String>,
    val emergencyAppsAllowedCount: Int = 3,
    val emergencyAppsUsedCount: Int = 0,
    val isOnline: Boolean = false,
    val onlineAllowedApps: Set<String> = emptySet()
)

object FocusState {
    private val _sessionRef = AtomicReference<FocusSession?>(null)
    private val _sessionFlow = MutableStateFlow<FocusSession?>(null)
    val sessionFlow: StateFlow<FocusSession?> = _sessionFlow.asStateFlow()

    @Volatile
    var pausedUntilMillis: Long = 0L

    val allowedEmergencyAppsFromApp = mutableSetOf<String>()

    fun allowEmergencyApp(pkg: String) {
        allowedEmergencyAppsFromApp.add(pkg)
    }

    fun isEmergencyAppAllowedFromApp(pkg: String): Boolean {
        return allowedEmergencyAppsFromApp.contains(pkg)
    }

    fun current(): FocusSession? = _sessionRef.get()

    fun isSessionActive(): Boolean {
        val s = _sessionRef.get() ?: return false
        return System.currentTimeMillis() < s.endTimeMillis
    }

    fun isPaused(): Boolean {
        return System.currentTimeMillis() < pausedUntilMillis
    }

    fun pause(durationMillis: Long) {
        pausedUntilMillis = System.currentTimeMillis() + durationMillis
    }

    private const val PREFS_NAME = "escapism_active_session_prefs"

    fun saveSession(context: Context, session: FocusSession) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("taskId", session.taskId)
            .putString("taskTitle", session.taskTitle)
            .putInt("totalDurationMin", session.totalDurationMin)
            .putLong("startTimeMillis", session.startTimeMillis)
            .putLong("endTimeMillis", session.endTimeMillis)
            .putLong("remainingSeconds", session.remainingSeconds)
            .putInt("emergencyAppsAllowedCount", session.emergencyAppsAllowedCount)
            .putInt("emergencyAppsUsedCount", session.emergencyAppsUsedCount)
            .putStringSet("emergencyApps", session.emergencyApps)
            .putStringSet("blockedApps", session.blockedApps)
            .putBoolean("isOnline", session.isOnline)
            .putStringSet("onlineAllowedApps", session.onlineAllowedApps)
            .apply()
    }

    fun clearSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun restoreIfActive(context: Context): FocusSession? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val endTimeMillis = prefs.getLong("endTimeMillis", 0L)
        val now = System.currentTimeMillis()
        if (endTimeMillis > now) {
            val taskId = prefs.getString("taskId", "") ?: ""
            if (taskId.isEmpty()) return null
            val session = FocusSession(
                taskId = taskId,
                taskTitle = prefs.getString("taskTitle", "Focus Task") ?: "Focus Task",
                totalDurationMin = prefs.getInt("totalDurationMin", 30),
                startTimeMillis = prefs.getLong("startTimeMillis", now),
                endTimeMillis = endTimeMillis,
                remainingSeconds = ((endTimeMillis - now) / 1000L).coerceAtLeast(0L),
                emergencyApps = prefs.getStringSet("emergencyApps", emptySet<String>()) ?: emptySet<String>(),
                blockedApps = prefs.getStringSet("blockedApps", emptySet<String>()) ?: emptySet<String>(),
                emergencyAppsAllowedCount = prefs.getInt("emergencyAppsAllowedCount", 3),
                emergencyAppsUsedCount = prefs.getInt("emergencyAppsUsedCount", 0),
                isOnline = prefs.getBoolean("isOnline", false),
                onlineAllowedApps = prefs.getStringSet("onlineAllowedApps", emptySet<String>()) ?: emptySet<String>()
            )
            startSession(session, context = null)
            return session
        } else if (endTimeMillis > 0L) {
            clearSession(context)
        }
        return null
    }

    fun startSession(session: FocusSession, context: Context? = null) {
        _sessionRef.set(session)
        _sessionFlow.value = session
        pausedUntilMillis = 0L
        allowedEmergencyAppsFromApp.clear()
        if (context != null) {
            saveSession(context, session)
        }
    }

    fun incrementEmergencyAppsUsed(context: Context? = null): Boolean {
        val s = _sessionRef.get() ?: return false
        if (s.emergencyAppsUsedCount >= s.emergencyAppsAllowedCount) {
            return false
        }
        val updated = s.copy(emergencyAppsUsedCount = s.emergencyAppsUsedCount + 1)
        _sessionRef.set(updated)
        _sessionFlow.value = updated
        if (context != null) {
            saveSession(context, updated)
        }
        return true
    }

    fun updateRemainingSeconds(sec: Long) {
        val s = _sessionRef.get()
        if (s != null) {
            val updated = s.copy(remainingSeconds = sec)
            _sessionRef.set(updated)
            _sessionFlow.value = updated
        }
    }

    fun endSession(context: Context? = null) {
        _sessionRef.set(null)
        _sessionFlow.value = null
        pausedUntilMillis = 0L
        allowedEmergencyAppsFromApp.clear()
        if (context != null) {
            clearSession(context)
        }
    }
}
