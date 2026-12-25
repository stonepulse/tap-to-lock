package com.pavel.taptolock

import android.content.Context
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticPreset(val id: Int) {
    /** System token 12: crisp minimal single click (~60 ms) */
    SINGLE_CLICK(0),

    /** Exact Pixel unlock token 9: TICK(1.0) -> 52ms -> CLICK(1.0) (~110 ms) */
    UNLOCK_LIKE(1),

    /** Mirror lock latch: CLICK(1.0) -> 52ms -> TICK(1.0) (~110 ms) */
    LOCK_LATCH(2);

    companion object {
        fun fromId(id: Int): HapticPreset =
            entries.firstOrNull { it.id == id } ?: LOCK_LATCH
    }
}

object HapticsHelper {

    private const val SYSTEM_UNLOCK_PAUSE_MS = 52
    // Slightly tighter than 52ms so CLICK -> TICK finishes cleanly before screen-off cancels haptics
    private const val LOCK_LATCH_PAUSE_MS = 38

    private val touchAttributes: VibrationAttributes by lazy {
        VibrationAttributes.Builder()
            .setUsage(VibrationAttributes.USAGE_TOUCH)
            .build()
    }

    private val accessibilityAttributes: VibrationAttributes by lazy {
        VibrationAttributes.Builder()
            .setUsage(VibrationAttributes.USAGE_ACCESSIBILITY)
            .build()
    }

    fun performNativeLockClick(context: Context, fromAccessibilityService: Boolean = false) {
        if (!AppPrefs.isHapticEnabled(context)) return
        val preset = AppPrefs.getHapticPreset(context)
        play(context, preset, fromAccessibilityService)
    }

    fun previewPreset(context: Context, preset: HapticPreset) {
        play(context, preset, fromAccessibilityService = false)
    }

    private fun play(context: Context, preset: HapticPreset, fromAccessibilityService: Boolean) {
        val vibratorManager = context.getSystemService(VibratorManager::class.java) ?: return
        val vibrator = vibratorManager.defaultVibrator
        if (!vibrator.hasVibrator()) return

        val effect = buildEffect(vibrator, preset)
        val attrs = if (fromAccessibilityService) accessibilityAttributes else touchAttributes
        vibrator.vibrate(effect, attrs)
    }

    private fun buildEffect(vibrator: Vibrator, preset: HapticPreset): VibrationEffect {
        val supportsPrimitives = vibrator.areAllPrimitivesSupported(
            VibrationEffect.Composition.PRIMITIVE_CLICK,
            VibrationEffect.Composition.PRIMITIVE_TICK
        )
        if (!supportsPrimitives) {
            return VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
        }

        return when (preset) {
            HapticPreset.SINGLE_CLICK -> VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.70f)
                .compose()

            HapticPreset.UNLOCK_LIKE -> VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1.0f, 0)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, SYSTEM_UNLOCK_PAUSE_MS)
                .compose()

            HapticPreset.LOCK_LATCH -> VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 0)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1.0f, LOCK_LATCH_PAUSE_MS)
                .compose()
        }
    }
}
