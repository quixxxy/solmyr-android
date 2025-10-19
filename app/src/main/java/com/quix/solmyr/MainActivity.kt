package com.quix.solmyr

import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.quix.solmyr.ui.ChecklistScreen
import com.quix.solmyr.ui.theme.ChecklistLockTheme
import com.quix.solmyr.util.KioskModeManager
import com.quix.solmyr.viewmodel.ChecklistViewModel
import com.quix.solmyr.viewmodel.ChecklistViewModelFactory

/**
 * MainActivity - Child Device Checklist Lock Screen
 *
 * Clean, refactored version with separated concerns:
 * - UI in ChecklistScreen.kt
 * - State management in ChecklistViewModel.kt
 * - Kiosk logic in KioskModeManager.kt
 * - Reusable components in ui/components/
 */
class MainActivity : ComponentActivity() {

    companion object {
        // Parent PIN for emergency override (change this to your own PIN)
        const val PARENT_PIN = "1234"
    }

    private val viewModel: ChecklistViewModel by viewModels {
        ChecklistViewModelFactory(applicationContext)
    }
    private lateinit var kioskModeManager: KioskModeManager
    private var isLockTaskModeActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize kiosk mode manager
        val devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponentName = ComponentName(this, SolmyrDeviceAdminReceiver::class.java)
        kioskModeManager = KioskModeManager(this, devicePolicyManager, adminComponentName)

        // Set up device owner kiosk if applicable
        if (kioskModeManager.isDeviceOwner()) {
            kioskModeManager.setupDeviceOwnerKiosk()
        }

        // Keep screen on while app is running
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Make the app fullscreen
        @Suppress("DEPRECATION")
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        // Start in lock task mode (kiosk mode)
        startKioskMode()

        // Monitor app lifecycle
        setupLifecycleObserver()

        // Handle back button
        setupBackPressHandler()

        setContent {
            ChecklistLockTheme {
                ChecklistScreen(
                    items = viewModel.checklistItems,
                    onItemCheckedChange = { itemId, isCompleted ->
                        viewModel.updateItem(itemId, isCompleted)
                        // Check if all completed and stop lock task mode
                        if (viewModel.areAllCompleted()) {
                            stopKioskMode()
                        }
                    },
                    onParentOverride = {
                        parentOverrideExit()
                    },
                    parentPin = PARENT_PIN
                )
            }
        }
    }

    /**
     * Set up lifecycle observer to monitor app state
     */
    private fun setupLifecycleObserver() {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onPause(owner: LifecycleOwner) {
                super.onPause(owner)
                // If checklist is not complete, try to bring app back to foreground
                if (!viewModel.areAllCompleted() && !isLockTaskModeActive) {
                    bringToForeground()
                }
            }

            override fun onResume(owner: LifecycleOwner) {
                super.onResume(owner)
                // Ensure we're still in lock task mode if not completed
                if (!viewModel.areAllCompleted() && !kioskModeManager.isInLockTaskMode()) {
                    startKioskMode()
                }
            }
        })
    }

    /**
     * Set up back button handler
     */
    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!viewModel.areAllCompleted()) {
                    Toast.makeText(
                        this@MainActivity,
                        "App locked until checklist is complete! 🔒",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    stopKioskMode()
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    /**
     * Parent override exit - unlocks and exits the app immediately
     */
    private fun parentOverrideExit() {
        Toast.makeText(
            this,
            "Parent override - Exiting app",
            Toast.LENGTH_SHORT
        ).show()
        stopKioskMode()
        finish()
    }

    /**
     * Start kiosk mode (Lock Task Mode)
     */
    private fun startKioskMode() {
        try {
            if (!kioskModeManager.isInLockTaskMode()) {
                startLockTask()
                isLockTaskModeActive = true
                kioskModeManager.showKioskActivatedMessage()
            }
        } catch (e: Exception) {
            kioskModeManager.showKioskSetupFailedMessage()
        }
    }

    /**
     * Stop kiosk mode when checklist is completed
     */
    private fun stopKioskMode() {
        try {
            if (kioskModeManager.isInLockTaskMode()) {
                stopLockTask()
                isLockTaskModeActive = false
                kioskModeManager.showDeviceUnlockedMessage()
            }
        } catch (e: Exception) {
            // Ignore errors when stopping lock task
        }
    }

    /**
     * Try to bring the app back to foreground
     */
    private fun bringToForeground() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up lock task mode if still active
        if (kioskModeManager.isInLockTaskMode()) {
            try {
                stopLockTask()
            } catch (e: Exception) {
                // Ignore errors
            }
        }
    }
}
