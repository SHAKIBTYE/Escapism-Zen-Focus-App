package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.AppDatabase
import com.example.data.TaskEntity
import com.example.service.AlarmReceiver
import com.example.worker.FocusNotificationWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object AlarmScheduler {
    private const val TAG = "AlarmScheduler"

    fun schedule(context: Context, task: TaskEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerTime = computeTriggerTime(task.date, task.time)
        if (triggerTime <= System.currentTimeMillis()) {
            Log.d(TAG, "Task time is in the past, not scheduling alarm for ${task.title}")
            return
        }

        // 1. Schedule Exact Alarm (start time -> rings and locks device)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(AlarmReceiver.EXTRA_TASK_ID, task.id)
            putExtra(AlarmReceiver.EXTRA_TASK_TITLE, task.title)
            putExtra(AlarmReceiver.EXTRA_TASK_DURATION, task.durationMin)
        }

        val requestCode = task.id.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Schedule 5-Minute Reminder Alarm ("near ring 5 mins ago")
        val reminderTriggerTime = triggerTime - 5 * 60 * 1000L
        if (reminderTriggerTime > System.currentTimeMillis()) {
            val reminderIntent = Intent(context, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_TRIGGER_REMINDER_ALARM
                putExtra(AlarmReceiver.EXTRA_TASK_ID, task.id)
                putExtra(AlarmReceiver.EXTRA_TASK_TITLE, task.title)
                putExtra(AlarmReceiver.EXTRA_TASK_DURATION, task.durationMin)
            }
            val reminderRequestCode = (task.id + "_reminder").hashCode()
            val reminderPendingIntent = PendingIntent.getBroadcast(
                context,
                reminderRequestCode,
                reminderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTriggerTime, reminderPendingIntent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTriggerTime, reminderPendingIntent)
                }
                Log.d(TAG, "Scheduled 5-min reminder alarm for task: ${task.title}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to schedule reminder alarm", e)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
            Log.d(TAG, "Scheduled alarm for task: ${task.title} at $triggerTime")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm", e)
        }

        FocusNotificationWorker.scheduleForTask(context, task, triggerTime)
    }

    fun cancel(context: Context, taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Cancel exact alarm
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)

        // Cancel 5-min reminder alarm
        val reminderIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_REMINDER_ALARM
        }
        val reminderPendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + "_reminder").hashCode(),
            reminderIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(reminderPendingIntent)

        FocusNotificationWorker.cancelForTask(context, taskId)
    }

    fun rescheduleAll(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val activeTasks = db.taskDao().getActiveTasks()
                activeTasks.forEach { task ->
                    schedule(context, task)
                }
                Log.d(TAG, "Rescheduled ${activeTasks.size} active tasks with alarms and WorkManager notifications")
            } catch (e: Exception) {
                Log.e(TAG, "Error rescheduling alarms", e)
            }
        }
    }

    fun computeTriggerTime(dateStr: String, timeStr: String): Long {
        return try {
            val parts = dateStr.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt() - 1
            val day = parts[2].toInt()

            val timeParts = timeStr.split(":")
            val hour = timeParts[0].toInt()
            val min = timeParts[1].toInt()

            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis
        } catch (e: Exception) {
            System.currentTimeMillis() + 60000L
        }
    }
}
