package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.MediaActionSound
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

object ShutterSoundHelper {

    enum class SoundType(val id: String, val title: String, val description: String) {
        DSLR_PRO("dslr_pro", "DSLR Pro Mechanical", "Realistic dual-click optical shutter"),
        ELECTRONIC("electronic", "Electronic Beep", "Crisp digital studio chime"),
        SUBTLE_SNAP("subtle_snap", "Subtle Snap", "Soft minimalist haptic click"),
        VINTAGE_CLICK("vintage_click", "Vintage Rangefinder", "Classic metallic mechanical pulse"),
        MUTE("mute", "Silent", "Muted shutter (haptics only)")
    }

    private var actionSound: MediaActionSound? = null

    init {
        try {
            actionSound = MediaActionSound().apply {
                load(MediaActionSound.SHUTTER_CLICK)
                load(MediaActionSound.START_VIDEO_RECORDING)
                load(MediaActionSound.STOP_VIDEO_RECORDING)
            }
        } catch (e: Exception) {
            Log.w("ShutterSoundHelper", "Could not pre-load MediaActionSound: ${e.message}")
        }
    }

    fun playShutterSound(context: Context, soundTypeId: String, isVideoStart: Boolean = false, isVideoStop: Boolean = false) {
        // Trigger tactile haptic feedback
        performHaptic(context)

        val soundType = SoundType.entries.find { it.id.equals(soundTypeId, ignoreCase = true) } ?: SoundType.DSLR_PRO
        if (soundType == SoundType.MUTE) return

        try {
            when (soundType) {
                SoundType.DSLR_PRO -> {
                    if (isVideoStart) {
                        actionSound?.play(MediaActionSound.START_VIDEO_RECORDING)
                    } else if (isVideoStop) {
                        actionSound?.play(MediaActionSound.STOP_VIDEO_RECORDING)
                    } else {
                        actionSound?.play(MediaActionSound.SHUTTER_CLICK)
                    }
                }
                SoundType.ELECTRONIC -> {
                    val toneGen = ToneGenerator(AudioManager.STREAM_SYSTEM, 75)
                    if (isVideoStart) {
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                    } else if (isVideoStop) {
                        toneGen.startTone(ToneGenerator.TONE_PROP_PROMPT, 140)
                    } else {
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 80)
                    }
                }
                SoundType.SUBTLE_SNAP -> {
                    val toneGen = ToneGenerator(AudioManager.STREAM_SYSTEM, 50)
                    toneGen.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 60)
                }
                SoundType.VINTAGE_CLICK -> {
                    val toneGen = ToneGenerator(AudioManager.STREAM_SYSTEM, 85)
                    toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
                }
                SoundType.MUTE -> {
                    // No sound
                }
            }
        } catch (e: Exception) {
            Log.e("ShutterSoundHelper", "Error playing shutter sound: ${e.message}")
        }
    }

    private fun performHaptic(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vibratorManager?.defaultVibrator
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(35)
                }
            }
        } catch (e: Exception) {
            // Ignore haptic failures
        }
    }
}
