package com.quix.solmyr.util

import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast

/**
 * Manager class for handling kiosk mode operations
 *
 * @param context Application context
 * @param devicePolicyManager Device policy manager instance
 * @param adminComponentName Component name for device admin receiver
 */
class KioskModeManager(
    private val context: Context,
    private val devicePolicyManager: DevicePolicyManager,
    private val adminComponentName: ComponentName
) {

    /**
     * Check if the app is currently the device owner
     */
    fun isDeviceOwner(): Boolean {
        return devicePolicyManager.isDeviceOwnerApp(context.packageName)
    }

    /**
     * Check if the app is currently in lock task mode
     */
    fun isInLockTaskMode(): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activityManager.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        } else {
            @Suppress("DEPRECATION")
            activityManager.isInLockTaskMode
        }
    }

    /**
     * Set up kiosk mode when app is device owner
     * This provides maximum lock control
     */
    fun setupDeviceOwnerKiosk() {
        if (!isDeviceOwner()) {
            return
        }

        try {
            // Set this app as lock task package
            devicePolicyManager.setLockTaskPackages(
                adminComponentName,
                arrayOf(context.packageName)
            )

            // Hide status bar (notification drawer)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                devicePolicyManager.setStatusBarDisabled(adminComponentName, true)
            }

            Toast.makeText(
                context,
                "Device Owner mode - Full kiosk control enabled",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Error setting up device owner: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Show a message indicating kiosk mode activation
     */
    fun showKioskActivatedMessage() {
        Toast.makeText(
            context,
            "Kiosk mode activated - Complete checklist to unlock",
            Toast.LENGTH_LONG
        ).show()
    }

    /**
     * Show a message when kiosk mode setup fails
     */
    fun showKioskSetupFailedMessage() {
        Toast.makeText(
            context,
            "Note: Full kiosk mode requires device owner setup",
            Toast.LENGTH_LONG
        ).show()
    }

    /**
     * Show a message when device is unlocked
     */
    fun showDeviceUnlockedMessage() {
        Toast.makeText(
            context,
            "Device unlocked! 🎉",
            Toast.LENGTH_SHORT
        ).show()
    }
}
