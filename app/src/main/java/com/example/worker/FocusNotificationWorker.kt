package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.TaskEntity
import java.util.concurrent.TimeUnit

class FocusNotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "FocusNotifyWorker"
        private const val CHANNEL_ID = "focus_block_work_notifications"
        private const val CHANNEL_NAME = "Focus Block Notifications"

        const val KEY_TASK_ID = "key_task_id"
        const val KEY_TASK_TITLE = "key_task_title"
        const val KEY_NOTIFY_TYPE = "key_notify_type"

        const val TYPE_STARTING_SOON = "STARTING_SOON"
        const val TYPE_STARTING_NOW = "STARTING_NOW"
        const val TYPE_ENDED = "ENDED"

        fun scheduleForTask(context: Context, task: TaskEntity, triggerTimeMillis: Long) {
            try {
                val workManager = WorkManager.getInstance(context)
                val now = System.currentTimeMillis()
                val durationMillis = task.durationMin * 60 * 1000L
                val endTimeMillis = triggerTimeMillis + durationMillis

                // 1. Schedule "About to start" (5 minutes before start)
                val startingSoonDelay = triggerTimeMillis - (5 * 60 * 1000L) - now
                if (startingSoonDelay > 0) {
                    val data = Data.Builder()
                        .putString(KEY_TASK_ID, task.id)
                        .putString(KEY_TASK_TITLE, task.title)
                        .putString(KEY_NOTIFY_TYPE, TYPE_STARTING_SOON)
                        .build()

                    val request = OneTimeWorkRequestBuilder<FocusNotificationWorker>()
                        .setInitialDelay(startingSoonDelay, TimeUnit.MILLISECONDS)
                        .setInputData(data)
                        .addTag(getWorkTag(task.id))
                        .build()

                    workManager.enqueueUniqueWork(
                        "${task.id}_soon",
                        ExistingWorkPolicy.REPLACE,
                        request
                    )
                }

                // 2. Schedule "Starting now" (at triggerTime)
                val startingNowDelay = triggerTimeMillis - now
                if (startingNowDelay > 0) {
                    val data = Data.Builder()
                        .putString(KEY_TASK_ID, task.id)
                        .putString(KEY_TASK_TITLE, task.title)
                        .putString(KEY_NOTIFY_TYPE, TYPE_STARTING_NOW)
                        .build()

                    val request = OneTimeWorkRequestBuilder<FocusNotificationWorker>()
                        .setInitialDelay(startingNowDelay, TimeUnit.MILLISECONDS)
                        .setInputData(data)
                        .addTag(getWorkTag(task.id))
                        .build()

                    workManager.enqueueUniqueWork(
                        "${task.id}_now",
                        ExistingWorkPolicy.REPLACE,
                        request
                    )
                }

                // 3. Schedule "Ended" (at endTime)
                val endedDelay = endTimeMillis - now
                if (endedDelay > 0) {
                    val data = Data.Builder()
                        .putString(KEY_TASK_ID, task.id)
                        .putString(KEY_TASK_TITLE, task.title)
                        .putString(KEY_NOTIFY_TYPE, TYPE_ENDED)
                        .build()

                    val request = OneTimeWorkRequestBuilder<FocusNotificationWorker>()
                        .setInitialDelay(endedDelay, TimeUnit.MILLISECONDS)
                        .setInputData(data)
                        .addTag(getWorkTag(task.id))
                        .build()

                    workManager.enqueueUniqueWork(
                        "${task.id}_end",
                        ExistingWorkPolicy.REPLACE,
                        request
                    )
                }
                Log.d(TAG, "Scheduled WorkManager notifications for task: ${task.title}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to schedule WorkManager notifications", e)
            }
        }

        fun cancelForTask(context: Context, taskId: String) {
            try {
                WorkManager.getInstance(context).cancelAllWorkByTag(getWorkTag(taskId))
                Log.d(TAG, "Cancelled WorkManager notifications for taskId: $taskId")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to cancel WorkManager notifications", e)
            }
        }

        private fun getWorkTag(taskId: String): String = "work_notify_$taskId"
    }

    override suspend fun doWork(): Result {
        val taskId = inputData.getString(KEY_TASK_ID) ?: ""
        val title = inputData.getString(KEY_TASK_TITLE) ?: "Focus Task"
        val notifyType = inputData.getString(KEY_NOTIFY_TYPE) ?: TYPE_STARTING_NOW

        createNotificationChannel()

        val (notificationTitle, notificationText) = when (notifyType) {
            TYPE_STARTING_SOON -> {
                Pair(
                    "⏰ Focus Block Starting Soon",
                    "\"$title\" will begin in 5 minutes. Prepare your space for deep focus."
                )
            }
            TYPE_STARTING_NOW -> {
                Pair(
                    "🎯 Focus Block Starting Now",
                    "\"$title\" is scheduled to start now. Enter Zen mode!"
                )
            }
            TYPE_ENDED -> {
                Pair(
                    "✨ Focus Block Completed",
                    "Great job! Your scheduled focus block \"$title\" has finished."
                )
            }
            else -> {
                Pair(
                    "📌 Focus Block Update",
                    "Update regarding your scheduled focus block \"$title\"."
                )
            }
        }

        sendNotification(taskId, notificationTitle, notificationText)
        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled focus block start and end times"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun sendNotification(taskId: String, title: String, text: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("taskId", taskId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (taskId + title).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifyId = (taskId + title).hashCode()
        nm.notify(notifyId, notification)
    }
}
