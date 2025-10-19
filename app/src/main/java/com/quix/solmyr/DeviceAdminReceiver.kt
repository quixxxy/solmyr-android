package com.quix.solmyr

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * DeviceAdminReceiver for Kiosk Mode
 *
 * This receiver allows the app to become a Device Owner,
 * which provides full kiosk mode capabilities including:
 * - Complete home button blocking
 * - Notification drawer blocking
 * - Preventing app from being uninstalled
 * - Full lock task mode enforcement
 */
class SolmyrDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(
            context,
            "Solmyr Device Admin enabled - Full kiosk mode active",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(
            context,
            "Solmyr Device Admin disabled",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onLockTaskModeEntering(context: Context, intent: Intent, pkg: String) {
        super.onLockTaskModeEntering(context, intent, pkg)
        Toast.makeText(
            context,
            "Kiosk mode locked - Complete checklist to unlock",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onLockTaskModeExiting(context: Context, intent: Intent) {
        super.onLockTaskModeExiting(context, intent)
        Toast.makeText(
            context,
            "Kiosk mode unlocked",
            Toast.LENGTH_SHORT
        ).show()
    }
}
