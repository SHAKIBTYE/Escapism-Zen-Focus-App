package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.app.Service
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.PreferencesManager
import com.example.data.SessionEntity
import com.example.util.SoundPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FocusService : Service() {

    private val serviceScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main + kotlinx.coroutines.SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    private var wakeLock: PowerManager.WakeLock? = null
    private var timerJob: Job? = null
    private var previousInterruptionFilter: Int? = null

    private fun enableDndIfGranted() {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm.isNotificationPolicyAccessGranted) {
                previousInterruptionFilter = nm.currentInterruptionFilter
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
            }
        } catch (e: Exception) {
            // Ignore DND permission / SecurityException errors
        }
    }

    private fun restoreDndIfGranted() {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm.isNotificationPolicyAccessGranted) {
                previousInterruptionFilter?.let { prev ->
                    nm.setInterruptionFilter(prev)
                }
            }
        } catch (e: Exception) {
            // Ignore DND errors
        }
    }

    companion object {
        const val ACTION_ALARM_FIRED = "com.example.action.ALARM_FIRED"
        const val ACTION_REMINDER_FIRED = "com.example.action.REMINDER_FIRED"
        const val ACTION_START_FOCUS = "com.example.action.START_FOCUS"
        const val ACTION_STOP_FOCUS = "com.example.action.STOP_FOCUS"
        const val ACTION_FOCUS_COMPLETED = "com.example.action.FOCUS_COMPLETED"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_DURATION = "extra_task_duration"

        const val CHANNEL_ID = "escapism_focus_channel"
        const val NOTIFICATION_ID = 1001

        fun startAlarm(context: Context, taskId: String, title: String, durationMin: Int) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_ALARM_FIRED
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_TASK_TITLE, title)
                putExtra(EXTRA_TASK_DURATION, durationMin)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun startReminderAlarm(context: Context, taskId: String, title: String, durationMin: Int) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_REMINDER_FIRED
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_TASK_TITLE, title)
                putExtra(EXTRA_TASK_DURATION, durationMin)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun startFocus(context: Context, taskId: String, title: String, durationMin: Int) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_START_FOCUS
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_TASK_TITLE, title)
                putExtra(EXTRA_TASK_DURATION, durationMin)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopFocus(context: Context) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_STOP_FOCUS
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent == null || intent.action == null) {
            val restored = FocusState.restoreIfActive(this)
            if (restored != null) {
                startForeground(NOTIFICATION_ID, buildNotification("Focus Session Active", "${restored.taskTitle} (${restored.totalDurationMin} min)", "focus", restored.taskId))
                startWatchdogTimer(restored.taskId, restored.taskTitle, restored.totalDurationMin, restored.startTimeMillis)
                enableDndIfGranted()
                if (!restored.isOnline) {
                    EscapismDeviceAdminReceiver.lockNow(this)
                }
            } else {
                stopSelf()
            }
            return START_STICKY
        }
        when (intent.action) {
            ACTION_ALARM_FIRED -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: ""
                val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Focus Task"
                val duration = intent.getIntExtra(EXTRA_TASK_DURATION, 30)

                startForeground(NOTIFICATION_ID, buildNotification("Escapism Alarm Ringing", title, "alarm", taskId))
                playAlarmAudio()

                val uiIntent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("navigate", "alarm")
                    putExtra("taskId", taskId)
                }
                startActivity(uiIntent)
            }
            ACTION_REMINDER_FIRED -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: ""
                val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Focus Task"
                val duration = intent.getIntExtra(EXTRA_TASK_DURATION, 30)

                startForeground(NOTIFICATION_ID, buildNotification("⏰ 5-Min Warning: $title", "Starts in 5 minutes! Prepare your space.", "alarm", taskId))
                serviceScope.launch(Dispatchers.IO) {
                    val prefs = PreferencesManager(this@FocusService).settingsFlow.first()
                    SoundPlayer.playReminderSound(prefs.soundType, durationSec = 10)
                }
            }
            ACTION_START_FOCUS -> {
                SoundPlayer.stop()
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: ""
                val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Focus Task"
                val duration = intent.getIntExtra(EXTRA_TASK_DURATION, 30)

                startForeground(NOTIFICATION_ID, buildNotification("Focus Session Active", "$title ($duration min)", "focus", taskId))

                serviceScope.launch(Dispatchers.IO) {
                    val prefs = PreferencesManager(this@FocusService).settingsFlow.first()
                    val db = AppDatabase.getDatabase(this@FocusService)
                    val task = db.taskDao().getTaskById(taskId)
                    val isOnline = task?.isOnline ?: false
                    val onlineAllowedApps = task?.onlineAllowedApps ?: emptySet()

                    val startTime = System.currentTimeMillis()
                    val durationMillis = duration * 60 * 1000L
                    val endTime = startTime + durationMillis

                    val session = FocusSession(
                        taskId = taskId,
                        taskTitle = title,
                        totalDurationMin = duration,
                        startTimeMillis = startTime,
                        endTimeMillis = endTime,
                        remainingSeconds = duration * 60L,
                        emergencyApps = prefs.emergencyAppPackages,
                        blockedApps = prefs.blockedAppPackages,
                        isOnline = isOnline,
                        onlineAllowedApps = onlineAllowedApps
                    )
                    FocusState.startSession(session, this@FocusService)
                    enableDndIfGranted()

                    // Immediately lock phone screen ONLY for offline tasks!
                    if (!isOnline) {
                        EscapismDeviceAdminReceiver.lockNow(this@FocusService)
                    }

                    startWatchdogTimer(taskId, title, duration, startTime)
                }
            }
            ACTION_STOP_FOCUS -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startWatchdogTimer(taskId: String, title: String, duration: Int, startTime: Long) {
        timerJob?.cancel()
        timerJob = serviceScope.launch(Dispatchers.Default) {
            while (true) {
                delay(1000L)
                val session = FocusState.current() ?: break
                val now = System.currentTimeMillis()
                val remainingMillis = session.endTimeMillis - now
                val remainingSec = (remainingMillis / 1000L).coerceAtLeast(0L)

                FocusState.updateRemainingSeconds(remainingSec)

                if (now >= session.endTimeMillis) {
                    // Focus complete!
                    handleFocusCompleted(taskId, title, duration, startTime)
                    break
                }
            }
        }
    }

    private suspend fun handleFocusCompleted(taskId: String, title: String, duration: Int, startTime: Long) {
        FocusState.endSession(this@FocusService)
        SoundPlayer.playAlarmSound("gentle", durationSec = 4) // Victory chime

        // Record completed session in Room DB
        val db = AppDatabase.getDatabase(this)
        db.sessionDao().insertSession(
            SessionEntity(
                taskId = taskId,
                taskTitle = title,
                plannedMin = duration,
                actualMin = duration,
                startedAt = startTime,
                endedAt = System.currentTimeMillis(),
                earlyUnlock = false,
                unlockReason = "Completed"
            )
        )

        // Mark task completed if it exists
        val task = db.taskDao().getTaskById(taskId)
        if (task != null) {
            db.taskDao().updateTask(task.copy(completed = true, completedAt = System.currentTimeMillis()))
        }
        com.example.worker.FocusNotificationWorker.cancelForTask(this, taskId)

        val completedIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("navigate", "complete")
            putExtra("taskId", taskId)
            putExtra("taskTitle", title)
            putExtra("durationMin", duration)
        }
        startActivity(completedIntent)

        stopSelf()
    }

    private fun playAlarmAudio() {
        serviceScope.launch(Dispatchers.IO) {
            val prefs = PreferencesManager(this@FocusService).settingsFlow.first()
            SoundPlayer.playAlarmSound(prefs.soundType, durationSec = 25)
        }
    }

    private fun buildNotification(title: String, text: String, navTarget: String, taskId: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("navigate", navTarget)
            putExtra("taskId", taskId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Escapism Focus & Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Shows active focus sessions and ringing alarms"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "escapism:FocusServiceWakeLock").apply {
                acquire(130 * 60 * 1000L) // max 130 min safety timeout
            }
        } catch (e: Exception) {
            // Ignore wakelock errors
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        restoreDndIfGranted()
        serviceScope.cancel()
        timerJob?.cancel()
        SoundPlayer.stop()
        try {
            wakeLock?.let {
                if (it.isHeld) it.release()
            }
        } catch (e: Exception) {
            // Ignore release errors
        }
        wakeLock = null
    }
}
