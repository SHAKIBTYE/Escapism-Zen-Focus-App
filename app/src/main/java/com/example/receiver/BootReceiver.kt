package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.AppDatabase
import com.example.util.AlarmScheduler
import com.example.util.TimeUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            Log.d("BootReceiver", "Reboot completed, rescheduling all future Escapism tasks")
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val today = TimeUtil.getTodayString()
                    val tomorrow = TimeUtil.getTomorrowString()

                    val todayTasks = db.taskDao().getTasksForDateFlow(today).first()
                    val tomorrowTasks = db.taskDao().getTasksForDateFlow(tomorrow).first()

                    for (task in (todayTasks + tomorrowTasks)) {
                        if (!task.completed && !task.skipped) {
                            AlarmScheduler.schedule(context, task)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("BootReceiver", "Failed to reschedule alarms", e)
                }
            }
        }
    }
}
