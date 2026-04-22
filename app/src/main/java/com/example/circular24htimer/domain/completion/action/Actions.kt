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
    override val id: String = "lock_screen"

    override suspend fun isAvailable(): Boolean = lockController.canLockNow()

    override suspend fun run(): ActionResult = if (lockController.lockNow()) {
        ActionResult.Success
    } else {
        ActionResult.NotAvailable("기기 관리자 권한이 비활성화되어 화면 잠금을 실행할 수 없습니다.")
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
