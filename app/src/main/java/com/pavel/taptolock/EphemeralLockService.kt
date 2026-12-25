package com.pavel.taptolock

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Ephemeral AccessibilityService that performs GLOBAL_ACTION_LOCK_SCREEN and immediately
 * disconnects itself. Receives zero accessibility events and cannot read window content.
 */
class EphemeralLockService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()

        if (JitLockController.consumeLockRequest()) {
            HapticsHelper.performNativeLockClick(this, fromAccessibilityService = true)
            val locked = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            JitLockController.onLockExecuted(this, locked)
        } else {
            // Safety net: if somehow enabled manually in System Settings, refuse to linger
            JitLockController.cleanupIfListed(this)
        }

        disableSelf()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: eventTypes = 0, canRetrieveWindowContent = false
    }

    override fun onInterrupt() {
        // Intentionally unused
    }
}
