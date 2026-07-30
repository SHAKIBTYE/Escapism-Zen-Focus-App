package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_TRIGGER_ALARM = "com.example.action.TRIGGER_ALARM"
        const val ACTION_TRIGGER_REMINDER_ALARM = "com.example.action.TRIGGER_REMINDER_ALARM"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TASK_TITLE = "task_title"
        const val EXTRA_TASK_DURATION = "task_duration"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Scheduled Focus Task"
        val duration = intent.getIntExtra(EXTRA_TASK_DURATION, 30)

        when (intent.action) {
            ACTION_TRIGGER_REMINDER_ALARM -> {
                Log.d("AlarmReceiver", "5-min early reminder alarm triggered for task: $title ($taskId)")
                FocusService.startReminderAlarm(context, taskId, title, duration)
            }
            else -> {
                Log.d("AlarmReceiver", "Alarm triggered for task: $title ($taskId)")
                FocusService.startAlarm(context, taskId, title, duration)
            }
        }
    }
}
