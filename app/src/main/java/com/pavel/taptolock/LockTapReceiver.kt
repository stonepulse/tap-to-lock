package com.pavel.taptolock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock

/**
 * Non-exported BroadcastReceiver invoked exclusively by our AppWidget PendingIntent.
 * Zero visual flash, zero Activity launch, zero disk I/O on the first tap of a double-tap.
 */
class LockTapReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_WIDGET_TAP) return

        if (AppPrefs.isDoubleTapEnabled(context)) {
            val now = SystemClock.elapsedRealtime()
            val delta = now - lastTapElapsedMs
            if (delta in 1L..DOUBLE_TAP_WINDOW_MS) {
                lastTapElapsedMs = 0L
                val pending = goAsync()
                JitLockController.requestLock(context, pending)
            } else {
                lastTapElapsedMs = now
            }
        } else {
            lastTapElapsedMs = 0L
            val pending = goAsync()
            JitLockController.requestLock(context, pending)
        }
    }

    companion object {
        const val ACTION_WIDGET_TAP = "com.pavel.taptolock.ACTION_WIDGET_TAP"
        private const val DOUBLE_TAP_WINDOW_MS = 380L

        @Volatile
        private var lastTapElapsedMs: Long = 0L
    }
}
