package com.example.service

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast

class EscapismDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(context, "Escapism Focus Lock enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "Disabling Escapism Device Admin will break your focus enforcement and alarm lock promise."
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(context, "Escapism Focus Lock disabled", Toast.LENGTH_SHORT).show()
    }

    companion object {
        fun getDpm(context: Context): DevicePolicyManager {
            return context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        }

        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context, EscapismDeviceAdminReceiver::class.java)
        }

        fun isAdminActive(context: Context): Boolean {
            val dpm = getDpm(context)
            return dpm.isAdminActive(getComponentName(context))
        }

        fun lockNow(context: Context): Boolean {
            return try {
                if (isAdminActive(context)) {
                    getDpm(context).lockNow()
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }
}
