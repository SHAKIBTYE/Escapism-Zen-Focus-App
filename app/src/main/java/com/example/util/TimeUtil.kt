package com.example.util

import com.example.data.SessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtil {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun getTodayString(): String {
        return dateFormat.format(Date())
    }

    fun getTomorrowString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return dateFormat.format(cal.time)
    }

    fun formatMinutesToDuration(min: Int): String {
        val h = min / 60
        val m = min % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun formatSecondsToMmSs(sec: Long): String {
        val m = sec / 60
        val s = sec % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    fun getGreeting(username: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            in 21..23 -> "Good night"
            else -> "Late night"
        }
        return if (username.isNotBlank()) {
            "$timeGreeting, $username"
        } else {
            timeGreeting
        }
    }

    fun calculateStreak(sessions: List<SessionEntity>): Int {
        if (sessions.isEmpty()) return 0
        val successfulSessions = sessions.filter { !it.earlyUnlock }
        if (successfulSessions.isEmpty()) return 0

        val completedDates = successfulSessions
            .map { dateFormat.format(Date(it.endedAt)) }
            .toSet()

        val todayStr = getTodayString()
        val yesterdayStr = getDateStringOffset(-1)

        var currentStreak = 0
        val startOffset = if (completedDates.contains(todayStr)) 0 else if (completedDates.contains(yesterdayStr)) -1 else return 0

        var offset = startOffset
        while (true) {
            val dateStr = getDateStringOffset(offset)
            if (completedDates.contains(dateStr)) {
                currentStreak++
                offset--
            } else {
                break
            }
        }
        return currentStreak
    }

    fun getDateStringOffset(dayOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        return dateFormat.format(cal.time)
    }

    fun isToday(timestamp: Long): Boolean {
        return dateFormat.format(Date(timestamp)) == getTodayString()
    }

    fun calculateTimeSavedMinutes(totalFocusMinutes: Int): Int {
        // As per PRD: total focused minutes * 2, on the assumption that every focused minute replaces ~2 mins of distraction
        return totalFocusMinutes * 2
    }
}
