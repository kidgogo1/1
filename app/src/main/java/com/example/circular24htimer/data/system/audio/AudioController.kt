package com.example.circular24htimer.data.system.audio

import android.content.Context
import android.media.AudioManager
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

interface AudioController {
    suspend fun fadeOutMusicVolume(totalDurationMs: Long = 3500L, steps: Int = 20)
}

class AudioControllerImpl(context: Context) : AudioController {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override suspend fun fadeOutMusicVolume(totalDurationMs: Long, steps: Int) {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (current <= 0) return

        val safeSteps = steps.coerceAtLeast(1)
        val stepDelayMs = (totalDurationMs / safeSteps).coerceAtLeast(16L)

        for (step in safeSteps downTo 1) {
            val next = (current * (step.toFloat() / safeSteps.toFloat())).roundToInt()
            val clamped = next.coerceIn(0, current)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
            delay(stepDelayMs)
        }

        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
    }
}
