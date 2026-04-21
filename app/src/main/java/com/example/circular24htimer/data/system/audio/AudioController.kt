package com.example.circular24htimer.data.system.audio

import android.content.Context
import android.media.AudioManager
import kotlinx.coroutines.delay

interface AudioController {
    suspend fun fadeOutMusicVolume(stepDelayMs: Long = 400)
}

class AudioControllerImpl(context: Context) : AudioController {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override suspend fun fadeOutMusicVolume(stepDelayMs: Long) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        for (v in max downTo 0) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0)
            delay(stepDelayMs)
        }
    }
}
