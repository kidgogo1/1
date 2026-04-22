package com.example.circular24htimer.presentation.timer

sealed interface TimerUiIntent {
    data class DragChanged(val angle: Float) : TimerUiIntent
    data object Start : TimerUiIntent
    data object Pause : TimerUiIntent
    data object Resume : TimerUiIntent
    data object Cancel : TimerUiIntent
    data object Reset : TimerUiIntent
    data object PrimaryAction : TimerUiIntent
    data class DurationInputChanged(val input: String) : TimerUiIntent
    data class ToggleFadeVolume(val enabled: Boolean) : TimerUiIntent
    data class ToggleLockScreen(val enabled: Boolean) : TimerUiIntent
    data class TogglePauseExternalMedia(val enabled: Boolean) : TimerUiIntent
    data object RequestAccessibilityPermission : TimerUiIntent
    data object ClearInfoMessage : TimerUiIntent
}
