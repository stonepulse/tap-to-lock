package com.pavel.taptolock

import android.Manifest
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

enum class LockAttemptResult {
    STARTED,
    MISSING_PERMISSION,
    IGNORED_DEBOUNCE,
    SECURITY_ERROR
}

/**
 * Delta-safe Just-In-Time (Ephemeral) Accessibility controller.
 *
 * - Never overwrites or disturbs other enabled AccessibilityServices (e.g. Gboard, LiveMedia).
 * - Adds only our own ComponentName right before locking and removes only our own ComponentName
 *   immediately after GLOBAL_ACTION_LOCK_SCREEN.
 * - Protected by a 1500 ms Watchdog rollback so the service can never remain stuck enabled.
 */
object JitLockController {

    private const val LOCK_COOLDOWN_MS = 1000L
    private const val WATCHDOG_TIMEOUT_MS = 1500L

    private val settingsLock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val lockInFlight = AtomicBoolean(false)
    private val pendingBroadcastResult = AtomicReference<BroadcastReceiver.PendingResult?>(null)
    private val activeWatchdog = AtomicReference<Runnable?>(null)

    @Volatile
    private var lastLockElapsedMs: Long = 0L

    fun selfComponent(context: Context): ComponentName =
        ComponentName(context.applicationContext, EphemeralLockService::class.java)

    fun hasWriteSecureSettings(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isSelfListedInEnabledServices(context: Context): Boolean {
        val raw = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        if (raw.isBlank()) return false

        val self = selfComponent(context)
        return raw.split(':').any { token ->
            token.isNotBlank() && ComponentName.unflattenFromString(token) == self
        }
    }

    fun requestLock(
        context: Context,
        pendingResult: BroadcastReceiver.PendingResult? = null
    ): LockAttemptResult {
        val appContext = context.applicationContext

        if (!hasWriteSecureSettings(appContext)) {
            pendingResult?.finish()
            return LockAttemptResult.MISSING_PERMISSION
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastLockElapsedMs < LOCK_COOLDOWN_MS) {
            pendingResult?.finish()
            return LockAttemptResult.IGNORED_DEBOUNCE
        }

        if (!lockInFlight.compareAndSet(false, true)) {
            pendingResult?.finish()
            return LockAttemptResult.IGNORED_DEBOUNCE
        }

        AppPrefs.setLastError(appContext, null)

        pendingBroadcastResult.getAndSet(pendingResult)?.finish()

        return try {
            enableSelfDelta(appContext)
            scheduleWatchdog(appContext)
            LockAttemptResult.STARTED
        } catch (t: Throwable) {
            AppPrefs.setLastError(
                appContext,
                appContext.getString(R.string.error_secure_settings_write, t.javaClass.simpleName)
            )
            completeCycle(appContext, recordCooldown = false)
            LockAttemptResult.SECURITY_ERROR
        }
    }

    /**
     * Called by EphemeralLockService inside onServiceConnected().
     * Returns true if this connection was initiated by our lock request.
     */
    fun consumeLockRequest(): Boolean = lockInFlight.get()

    fun onLockExecuted(context: Context, succeeded: Boolean) {
        val appContext = context.applicationContext
        if (!succeeded) {
            AppPrefs.setLastError(appContext, appContext.getString(R.string.error_lock_action_failed))
        }
        disableSelfDelta(appContext)
        completeCycle(appContext, recordCooldown = succeeded)
    }

    fun cleanupIfListed(context: Context) {
        val appContext = context.applicationContext
        if (!hasWriteSecureSettings(appContext)) return
        runCatching { disableSelfDelta(appContext) }
    }

    private fun enableSelfDelta(context: Context) {
        synchronized(settingsLock) {
            val cr = context.contentResolver
            val self = selfComponent(context)
            val raw = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()

            val preserved = raw.split(':')
                .map { it.trim() }
                .filter { token ->
                    token.isNotEmpty() && ComponentName.unflattenFromString(token) != self
                }
                .toMutableList()

            preserved.add(self.flattenToString())

            Settings.Secure.putString(
                cr,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                preserved.joinToString(":")
            )

            // Skip extra IPC read when other AccessibilityServices are already active (flag is already 1)
            if (preserved.size == 1) {
                val currentlyEnabled = Settings.Secure.getInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
                if (currentlyEnabled != 1) {
                    Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
                }
            }
        }
    }

    private fun disableSelfDelta(context: Context) {
        synchronized(settingsLock) {
            val cr = context.contentResolver
            val self = selfComponent(context)
            val raw = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()

            val remaining = raw.split(':')
                .map { it.trim() }
                .filter { token ->
                    token.isNotEmpty() && ComponentName.unflattenFromString(token) != self
                }

            val updated = remaining.joinToString(":")
            if (updated != raw) {
                Settings.Secure.putString(
                    cr,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    updated
                )
            }

            // Only disable global flag when NO other AccessibilityServices remain
            if (remaining.isEmpty()) {
                Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
            }
        }
    }

    private fun scheduleWatchdog(context: Context) {
        cancelWatchdog()
        val runnable = Runnable {
            if (lockInFlight.get()) {
                AppPrefs.setLastError(
                    context,
                    context.getString(R.string.error_watchdog_timeout)
                )
                runCatching { disableSelfDelta(context) }
                completeCycle(context, recordCooldown = false)
            }
        }
        activeWatchdog.set(runnable)
        mainHandler.postDelayed(runnable, WATCHDOG_TIMEOUT_MS)
    }

    private fun cancelWatchdog() {
        activeWatchdog.getAndSet(null)?.let { mainHandler.removeCallbacks(it) }
    }

    private fun completeCycle(context: Context, recordCooldown: Boolean) {
        cancelWatchdog()
        if (recordCooldown) {
            lastLockElapsedMs = SystemClock.elapsedRealtime()
        }
        lockInFlight.set(false)
        pendingBroadcastResult.getAndSet(null)?.finish()
    }
}
