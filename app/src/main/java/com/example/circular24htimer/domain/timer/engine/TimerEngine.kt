package com.example.circular24htimer.domain.timer.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class TimerEngine {
    private val _remaining = MutableStateFlow(Duration.ZERO)
    val remaining: StateFlow<Duration> = _remaining.asStateFlow()

    private var timerJob: Job? = null

    fun start(scope: CoroutineScope, initial: Duration, onFinished: () -> Unit) {
        timerJob?.cancel()
        _remaining.value = initial
        timerJob = scope.launch {
            while (isActive && _remaining.value > Duration.ZERO) {
                delay(1000)
                val next = _remaining.value - 1.seconds
                _remaining.value = if (next.isNegative()) Duration.ZERO else next
            }
            if (_remaining.value == Duration.ZERO) onFinished()
        }
    }

    fun pause() {
        timerJob?.cancel()
    }

    fun cancel() {
        timerJob?.cancel()
        _remaining.value = Duration.ZERO
    }
}
