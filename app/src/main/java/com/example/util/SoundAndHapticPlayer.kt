package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.SoundChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundAndHapticPlayer {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playCompletionFeedback(context: Context, soundChoice: SoundChoice, soundEnabled: Boolean) {
        triggerGentleVibration(context)
        if (!soundEnabled) return
        playSound(soundChoice)
    }

    fun playSound(soundChoice: SoundChoice) {
        scope.launch {
            var generator: ToneGenerator? = null
            try {
                generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                when (soundChoice) {
                    SoundChoice.BELL -> {
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP, 220)
                    }
                    SoundChoice.CHIME -> {
                        generator.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                        delay(200)
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 240)
                    }
                    SoundChoice.CHIRP -> {
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 140)
                        delay(160)
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                    }
                    SoundChoice.SPARKLE -> {
                        generator.startTone(ToneGenerator.TONE_PROP_ACK, 130)
                        delay(150)
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP, 130)
                        delay(150)
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 240)
                    }
                }
                delay(350)
            } catch (_: Exception) {
                // Ignore audio hardware issues on headless/emulated environments
            } finally {
                try {
                    generator?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerGentleVibration(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(180L)
                }
            }
        } catch (_: Exception) {
        }
    }
}
