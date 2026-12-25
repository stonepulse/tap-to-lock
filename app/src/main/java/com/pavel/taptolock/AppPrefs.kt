package com.pavel.taptolock

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object AppPrefs {
    private const val PREFS_NAME = "tap_to_lock_prefs"
    private const val KEY_DOUBLE_TAP = "double_tap_enabled"
    private const val KEY_HAPTIC = "haptic_enabled"
    private const val KEY_HAPTIC_PRESET = "haptic_preset"
    private const val KEY_OUTLINE = "outline_visible"
    private const val KEY_LAST_ERROR = "last_error"

    @Volatile private var cachedDoubleTap: Boolean? = null
    @Volatile private var cachedHaptic: Boolean? = null
    @Volatile private var cachedPreset: HapticPreset? = null
    @Volatile private var cachedLastError: String? = null
    @Volatile private var lastErrorLoaded: Boolean = false

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isDoubleTapEnabled(context: Context): Boolean =
        cachedDoubleTap ?: prefs(context).getBoolean(KEY_DOUBLE_TAP, true).also { cachedDoubleTap = it }

    fun setDoubleTapEnabled(context: Context, enabled: Boolean) {
        cachedDoubleTap = enabled
        prefs(context).edit { putBoolean(KEY_DOUBLE_TAP, enabled) }
    }

    fun isHapticEnabled(context: Context): Boolean =
        cachedHaptic ?: prefs(context).getBoolean(KEY_HAPTIC, true).also { cachedHaptic = it }

    fun setHapticEnabled(context: Context, enabled: Boolean) {
        cachedHaptic = enabled
        prefs(context).edit { putBoolean(KEY_HAPTIC, enabled) }
    }

    fun getHapticPreset(context: Context): HapticPreset =
        cachedPreset ?: HapticPreset.fromId(
            prefs(context).getInt(KEY_HAPTIC_PRESET, HapticPreset.LOCK_LATCH.id)
        ).also { cachedPreset = it }

    fun setHapticPreset(context: Context, preset: HapticPreset) {
        cachedPreset = preset
        prefs(context).edit { putInt(KEY_HAPTIC_PRESET, preset.id) }
    }

    fun isOutlineVisible(context: Context): Boolean =
        prefs(context).getBoolean(KEY_OUTLINE, false)

    fun setOutlineVisible(context: Context, visible: Boolean) {
        prefs(context).edit { putBoolean(KEY_OUTLINE, visible) }
    }

    fun getLastError(context: Context): String? {
        if (!lastErrorLoaded) {
            cachedLastError = prefs(context).getString(KEY_LAST_ERROR, null)
            lastErrorLoaded = true
        }
        return cachedLastError
    }

    fun setLastError(context: Context, message: String?) {
        val normalized = message?.takeIf { it.isNotBlank() }
        if (lastErrorLoaded && cachedLastError == normalized) return
        cachedLastError = normalized
        lastErrorLoaded = true
        prefs(context).edit {
            if (normalized == null) remove(KEY_LAST_ERROR) else putString(KEY_LAST_ERROR, normalized)
        }
    }
}
