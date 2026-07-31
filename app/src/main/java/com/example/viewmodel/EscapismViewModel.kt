package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCatalog
import com.example.data.AppDatabase
import com.example.data.CatalogApp
import com.example.data.EscapismSettings
import com.example.data.JournalEntity
import com.example.data.PreferencesManager
import com.example.data.SessionEntity
import com.example.data.TaskEntity
import com.example.service.AppBlockerService
import com.example.service.EscapismDeviceAdminReceiver
import com.example.service.FocusService
import com.example.service.FocusSession
import com.example.service.FocusState
import com.example.util.AlarmScheduler
import com.example.util.TimeUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EscapismViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val prefsManager = PreferencesManager(application)

    val settings: StateFlow<EscapismSettings> = prefsManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EscapismSettings())

    val todayTasks: StateFlow<List<TaskEntity>> = db.taskDao().getTasksForDateFlow(TimeUtil.getTodayString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tomorrowTasks: StateFlow<List<TaskEntity>> = db.taskDao().getTasksForDateFlow(TimeUtil.getTomorrowString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSessions: StateFlow<List<SessionEntity>> = db.sessionDao().getRecentSessionsFlow(50)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessions: StateFlow<List<SessionEntity>> = db.sessionDao().getAllSessionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<TaskEntity>> = db.taskDao().getAllTasksFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayJournal: StateFlow<JournalEntity?> = db.journalDao().getJournalForDateFlow(TimeUtil.getTodayString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeFocusSession: StateFlow<FocusSession?> = FocusState.sessionFlow

    private val _deviceAdminGranted = MutableStateFlow(false)
    val deviceAdminGranted: StateFlow<Boolean> = _deviceAdminGranted

    private val _accessibilityGranted = MutableStateFlow(false)
    val accessibilityGranted: StateFlow<Boolean> = _accessibilityGranted

    private val _dndGranted = MutableStateFlow(false)
    val dndGranted: StateFlow<Boolean> = _dndGranted

    init {
        checkPermissions()
        // Ensure default reading / activity tasks are available if DB is brand new
        seedDefaultTasksIfEmpty()
    }

    fun checkPermissions() {
        val context = getApplication<Application>()
        val isAdmin = EscapismDeviceAdminReceiver.isAdminActive(context)
        _deviceAdminGranted.value = isAdmin

        val isAccess = isAccessibilityServiceEnabled(context, AppBlockerService::class.java)
        _accessibilityGranted.value = isAccess

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val isDnd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) nm.isNotificationPolicyAccessGranted else true
        _dndGranted.value = isDnd

        viewModelScope.launch {
            prefsManager.setDeviceAdminEnabled(isAdmin)
            prefsManager.setAccessibilityEnabled(isAccess)
        }
    }

    private fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
        val expectedComponentName = "${context.packageName}/${serviceClass.name}"
        val enabledServicesSetting = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val stringColonSplitter = TextUtils.SimpleStringSplitter(':')
        stringColonSplitter.setString(enabledServicesSetting)
        while (stringColonSplitter.hasNext()) {
            val componentName = stringColonSplitter.next()
            if (componentName.equals(expectedComponentName, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    fun addTask(
        title: String,
        time: String,
        durationMin: Int,
        priority: String,
        date: String,
        isOnline: Boolean = false,
        onlineAllowedApps: Set<String> = emptySet()
    ) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title.trim(),
                time = time,
                durationMin = durationMin,
                priority = priority,
                date = date,
                isOnline = isOnline,
                onlineAllowedApps = onlineAllowedApps
            )
            db.taskDao().insertTask(task)
            AlarmScheduler.schedule(getApplication(), task)
        }
    }

    fun addTask(
        title: String,
        time: String,
        durationMin: Int,
        priority: String,
        isToday: Boolean
    ) {
        val dateStr = if (isToday) TimeUtil.getTodayString() else TimeUtil.getTomorrowString()
        addTask(title, time, durationMin, priority, dateStr, false, emptySet())
    }

    fun getInstalledLaunchableApps(): List<CatalogApp> {
        val pm = getApplication<Application>().packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return resolveInfos.mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            val name = info.loadLabel(pm).toString()
            CatalogApp(pkg, name, "online", 0)
        }.distinctBy { it.packageName }.sortedBy { it.displayName }
    }

    fun getTasksForDateFlow(dateStr: String): Flow<List<TaskEntity>> {
        return db.taskDao().getTasksForDateFlow(dateStr)
    }

    fun getTasksBetweenDatesFlow(startStr: String, endStr: String): Flow<List<TaskEntity>> {
        return db.taskDao().getTasksBetweenDatesFlow(startStr, endStr)
    }

    fun completeTaskEarly(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(completed = true, completedAt = System.currentTimeMillis())
            db.taskDao().updateTask(updated)
            AlarmScheduler.cancel(getApplication(), task.id)

            // Log a session for this early completion
            db.sessionDao().insertSession(
                SessionEntity(
                    taskId = task.id,
                    taskTitle = task.title,
                    plannedMin = task.durationMin,
                    actualMin = task.durationMin,
                    startedAt = System.currentTimeMillis() - task.durationMin * 60 * 1000L,
                    endedAt = System.currentTimeMillis(),
                    earlyUnlock = false,
                    unlockReason = "Completed Early"
                )
            )
        }
    }

    fun skipTask(task: TaskEntity, reason: String) {
        viewModelScope.launch {
            val updated = task.copy(
                skipped = true,
                skipReason = reason.trim(),
                completedAt = System.currentTimeMillis()
            )
            db.taskDao().updateTask(updated)
            AlarmScheduler.cancel(getApplication(), task.id)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            db.taskDao().deleteTask(task)
            AlarmScheduler.cancel(getApplication(), task.id)
        }
    }

    suspend fun getTaskById(taskId: String): TaskEntity? {
        return db.taskDao().getTaskById(taskId)
    }

    fun startFocusSession(taskId: String, taskTitle: String, durationMin: Int) {
        FocusService.startFocus(getApplication(), taskId, taskTitle, durationMin)
    }

    fun addExtraTimeAndRestart(task: TaskEntity, extraMin: Int) {
        viewModelScope.launch {
            val updated = task.copy(
                completed = false,
                durationMin = task.durationMin + extraMin
            )
            db.taskDao().updateTask(updated)
            AlarmScheduler.schedule(getApplication(), updated)
        }
        startFocusSession(task.id, task.title, extraMin)
    }

    fun pauseEmergencyApp(pkg: String) {
        FocusState.allowEmergencyApp(pkg)
        FocusState.pause(120_000L) // Start 2-minute emergency window timer
        FocusState.incrementEmergencyAppsUsed(getApplication<Application>())
        viewModelScope.launch {
            prefsManager.incrementEmergencyWindowsUsedThisWeek()
        }
        try {
            Toast.makeText(getApplication(), "⏰ Emergency App Window: 2-Minute Timer Started!", Toast.LENGTH_LONG).show()
            val pm = getApplication<Application>().packageManager
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                getApplication<Application>().startActivity(intent)
            }
        } catch (e: Exception) {
            // Ignore launch error if app not installed
        }
    }

    fun endFocusWithPin(reason: String) {
        val session = FocusState.current()
        if (session != null) {
            val elapsedMin = ((System.currentTimeMillis() - session.startTimeMillis) / 60000L).toInt().coerceAtLeast(1)
            viewModelScope.launch {
                db.sessionDao().insertSession(
                    SessionEntity(
                        taskId = session.taskId,
                        taskTitle = session.taskTitle,
                        plannedMin = session.totalDurationMin,
                        actualMin = elapsedMin,
                        startedAt = session.startTimeMillis,
                        endedAt = System.currentTimeMillis(),
                        earlyUnlock = true,
                        unlockReason = reason
                    )
                )
            }
        }
        FocusState.endSession()
        FocusService.stopFocus(getApplication())
    }

    fun saveJournal(text: String, rating: Int) {
        viewModelScope.launch {
            db.journalDao().saveJournal(
                JournalEntity(
                    date = TimeUtil.getTodayString(),
                    text = text.trim(),
                    rating = rating
                )
            )
        }
    }

    fun setOnboardingComplete(complete: Boolean) {
        viewModelScope.launch {
            prefsManager.setOnboardingComplete(complete)
        }
    }

    fun setUsername(name: String) {
        viewModelScope.launch {
            prefsManager.setUsername(name.trim())
        }
    }

    fun setPin(pin: String, hint: String) {
        viewModelScope.launch {
            prefsManager.setPin(pin, hint.trim())
        }
    }

    fun verifyPin(pin: String): Boolean {
        return prefsManager.verifyPin(pin, settings.value.pinHash)
    }

    fun setSoundType(sound: String) {
        viewModelScope.launch {
            prefsManager.setSoundType(sound)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setVibrationEnabled(enabled)
        }
    }

    fun setEmergencyPackages(packages: Set<String>) {
        viewModelScope.launch {
            prefsManager.setEmergencyPackages(packages)
        }
    }

    fun setBlockedPackages(packages: Set<String>) {
        viewModelScope.launch {
            prefsManager.setBlockedPackages(packages)
        }
    }

    fun addCustomQuote(quote: String) {
        if (quote.isNotBlank()) {
            viewModelScope.launch {
                prefsManager.addCustomQuote(quote.trim())
            }
        }
    }

    fun deleteCustomQuote(quote: String) {
        viewModelScope.launch {
            prefsManager.deleteCustomQuote(quote)
        }
    }

    fun setLockTaskModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setLockTaskModeEnabled(enabled)
        }
    }

    fun setZeroNotificationsPolicy(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setZeroNotificationsPolicy(enabled)
        }
    }

    fun setEmergencyRepeatCallerBypass(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setEmergencyRepeatCallerBypass(enabled)
        }
    }

    fun setIntentFrictionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setIntentFrictionEnabled(enabled)
        }
    }

    fun resetEmergencyWindowsUsedThisWeek() {
        viewModelScope.launch {
            prefsManager.resetEmergencyWindowsUsedThisWeek()
        }
    }

    fun exportSettingsJson(): String {
        val s = settings.value
        return """
        {
          "version": "1.1.0",
          "username": "${s.username}",
          "soundType": "${s.soundType}",
          "vibrationEnabled": ${s.vibrationEnabled},
          "deviceAdminEnabled": ${s.deviceAdminEnabled},
          "lockTaskModeEnabled": ${s.lockTaskModeEnabled},
          "zeroNotificationsPolicy": ${s.zeroNotificationsPolicy},
          "emergencyRepeatCallerBypass": ${s.emergencyRepeatCallerBypass},
          "intentFrictionEnabled": ${s.intentFrictionEnabled},
          "customQuotesCount": ${s.customQuotes.size},
          "emergencyPackagesCount": ${s.emergencyAppPackages.size},
          "blockedPackagesCount": ${s.blockedAppPackages.size}
        }
        """.trimIndent()
    }

    private fun seedDefaultTasksIfEmpty() {
        viewModelScope.launch {
            val today = TimeUtil.getTodayString()
            val tomorrow = TimeUtil.getTomorrowString()
            // Add a friendly default reading goal task if empty
            val currentTasks = db.taskDao().getTasksForDateFlow(today).first()
            if (currentTasks.isEmpty()) {
                val demoTask = TaskEntity(
                    title = "Read 20 pages of Atomic Habits (Offline Goal)",
                    time = "18:00",
                    durationMin = 30,
                    priority = "high",
                    date = today
                )
                db.taskDao().insertTask(demoTask)
            }
        }
    }

    fun exportData(context: android.content.Context, uri: android.net.Uri, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            try {
                val tasks = db.taskDao().getAllTasksFlow().first()
                val sessions = db.sessionDao().getAllSessionsFlow().first()
                val journals = db.journalDao().getAllJournalsFlow().first()
                val currentSettings = settings.value
                
                val exportData = com.example.data.ExportData(
                    version = 1,
                    tasks = tasks,
                    sessions = sessions,
                    journals = journals,
                    settings = currentSettings
                )
                
                val success = com.example.util.DataExporter.exportData(context, uri, exportData)
                if (success) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onSuccess() }
                } else {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onError() }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onError() }
            }
        }
    }
}
