package com.example.circular24htimer.core.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

enum class TimerStatus { Idle, Running, Paused, Finished, Canceled }

data class CompletionOptions(
    val fadeVolumeEnabled: Boolean = false,
    val lockScreenEnabled: Boolean = false,
    val pauseExternalMediaEnabled: Boolean = false,
)

data class TimerUiModel(
    val selectedDuration: Duration = Duration.ZERO,
    val remainingDuration: Duration = Duration.ZERO,
    val status: TimerStatus = TimerStatus.Idle,
    val options: CompletionOptions = CompletionOptions(),
) {
    val maxDuration: Duration = 24.hours
}
