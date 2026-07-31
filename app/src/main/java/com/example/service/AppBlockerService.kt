package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.accessibility.AccessibilityEvent
import com.example.MainActivity

class AppBlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkgName = event.packageName?.toString() ?: return

        // 1. Never intercept system packages, launchers, keyboards, or ourselves
        if (pkgName == packageName ||
            pkgName == "android" ||
            pkgName.contains("launcher", ignoreCase = true) ||
            pkgName.contains("inputmethod", ignoreCase = true) ||
            pkgName.contains("systemui", ignoreCase = true)
        ) {
            return
        }

        // 2. Check if focus session is active (or restore after reboot/process kill)
        val session = FocusState.current() ?: FocusState.restoreIfActive(this) ?: return
        if (!FocusState.isSessionActive()) return

        val isEmergency = session.emergencyApps.contains(pkgName)

        // 3. Check if we are currently in an emergency pause window (2-minute timer)
        if (FocusState.isPaused()) {
            // During an emergency pause, ONLY emergency apps are allowed! Block all other non-emergency apps.
            if (isEmergency) {
                return
            }
        }

        // 4. Check if package is an emergency app explicitly allowed from inside the app
        val isEmergencyAllowed = isEmergency && FocusState.isEmergencyAppAllowedFromApp(pkgName)
        if (isEmergencyAllowed) {
            return
        }

        val shouldBlock = if (session.isOnline) {
            // Online mode: strict allowlist model (block if not in onlineAllowedApps and not emergency)
            !session.onlineAllowedApps.contains(pkgName) && !isEmergency
        } else {
            // Offline mode (Phone Locked): strict lock model.
            // Block EVERY app (including launcher/homescreen and non-emergency apps) so user cannot leave Zen mode.
            !isEmergency
        }

        if (shouldBlock) {
            // Block launch! Return user to focus screen
            vibrateBlockFeedback()

            val focusIntent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("navigate", "focus")
                putExtra("taskId", session.taskId)
            }
            startActivity(focusIntent)

            // Re-lock device only in offline mode
            if (!session.isOnline) {
                EscapismDeviceAdminReceiver.lockNow(this)
            }
        }
    }

    override fun onInterrupt() {
        // Required override
    }

    private fun vibrateBlockFeedback() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(150)
            }
        } catch (e: Exception) {
            // Ignore vibration errors
        }
    }
}
