package com.example.circular24htimer.data.system.media

import android.content.Context
import android.media.AudioManager

interface ExternalMediaController {
    fun requestPauseByAudioFocus(): Boolean
}

class ExternalMediaControllerImpl(context: Context) : ExternalMediaController {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override fun requestPauseByAudioFocus(): Boolean {
        @Suppress("DEPRECATION")
        val result = audioManager.requestAudioFocus(
            null,
            AudioManager.STREAM_MUSIC,
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT,
        )
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }
}
