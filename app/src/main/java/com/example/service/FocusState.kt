package com.example.service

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
    val emergencyAppsUsedCount: Int = 0
)

object FocusState {
    private val _sessionRef = AtomicReference<FocusSession?>(null)
    private val _sessionFlow = MutableStateFlow<FocusSession?>(null)
    val sessionFlow: StateFlow<FocusSession?> = _sessionFlow.asStateFlow()

    @Volatile
    var pausedUntilMillis: Long = 0L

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

    fun startSession(session: FocusSession) {
        _sessionRef.set(session)
        _sessionFlow.value = session
        pausedUntilMillis = 0L
    }

    fun updateRemainingSeconds(sec: Long) {
        val s = _sessionRef.get()
        if (s != null) {
            val updated = s.copy(remainingSeconds = sec)
            _sessionRef.set(updated)
            _sessionFlow.value = updated
        }
    }

    fun endSession() {
        _sessionRef.set(null)
        _sessionFlow.value = null
        pausedUntilMillis = 0L
    }
}
