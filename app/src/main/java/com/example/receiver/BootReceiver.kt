package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.service.FocusService
import com.example.service.FocusState
import com.example.util.AlarmScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            Log.d("BootReceiver", "Reboot completed, checking active session and rescheduling tasks")
            // 1. Immediately restore any active session so rebooting does not defeat Focus Lock
            val activeSession = FocusState.restoreIfActive(context)
            if (activeSession != null) {
                Log.d("BootReceiver", "Restored active focus session after boot: ${activeSession.taskTitle}")
                FocusService.startFocus(
                    context,
                    activeSession.taskId,
                    activeSession.taskTitle,
                    activeSession.totalDurationMin
                )
            }

            // 2. Reschedule future alarms
            AlarmScheduler.rescheduleAll(context)
        }
    }
}
