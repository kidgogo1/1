package com.example.circular24htimer.domain.completion.action

import com.example.circular24htimer.data.system.audio.AudioController
import com.example.circular24htimer.data.system.device.DeviceLockController
import com.example.circular24htimer.data.system.media.ExternalMediaController

class FadeVolumeAction(
    private val audioController: AudioController,
) : TimerCompletionAction {
    override val id: String = "fade_volume"

    override suspend fun isAvailable(): Boolean = true

    override suspend fun run(): ActionResult = runCatching {
        audioController.fadeOutMusicVolume()
        ActionResult.Success
    }.getOrElse { ActionResult.Failed(it.message ?: "volume failed") }
}

class LockScreenAction(
    private val lockController: DeviceLockController,
) : TimerCompletionAction {
    override val id: String = "screen_off"

    override suspend fun isAvailable(): Boolean = lockController.canTurnScreenOff()

    override suspend fun run(): ActionResult = if (lockController.turnScreenOff()) {
        ActionResult.Success
    } else {
        ActionResult.NotAvailable("접근성 서비스가 꺼져 있어 화면 끄기를 실행할 수 없습니다.")
    }
}

class PauseExternalMediaAction(
    private val controller: ExternalMediaController,
) : TimerCompletionAction {
    override val id: String = "pause_external_media"

    override suspend fun isAvailable(): Boolean = true

    override suspend fun run(): ActionResult = if (controller.requestPauseByAudioFocus()) {
        ActionResult.Success
    } else {
        ActionResult.NotAvailable("Audio focus denied")
    }
}
