package com.example.circular24htimer.presentation.timer

import com.example.circular24htimer.core.model.CompletionOptions
import com.example.circular24htimer.core.model.TimerStatus
import kotlin.time.Duration

data class TimerUiState(
    val selectedDuration: Duration = Duration.ZERO,
    val remainingDuration: Duration = Duration.ZERO,
    val status: TimerStatus = TimerStatus.Idle,
    val ringAngle: Float = 0f,
    val options: CompletionOptions = CompletionOptions(),
    val canTurnScreenOffNow: Boolean = false,
    val infoMessage: String? = null,
    val durationInput: String = "00:00:00",
    val durationInputError: String? = null,
)
