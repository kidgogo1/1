package com.example.circular24htimer.domain.timer.mapper

import kotlin.math.roundToLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

class AngleTimeMapper(
    private val maxDuration: Duration = 24.hours,
) {
    fun angleToDuration(angle: Float): Duration {
        val normalized = ((angle % 360f) + 360f) % 360f
        val ratio = normalized / 360f
        val seconds = (maxDuration.inWholeSeconds * ratio).roundToLong()
        return seconds.seconds
    }

    fun durationToAngle(duration: Duration): Float {
        if (maxDuration == Duration.ZERO) return 0f
        val safe = duration.coerceIn(Duration.ZERO, maxDuration)
        return (safe.inWholeSeconds.toFloat() / maxDuration.inWholeSeconds) * 360f
    }
}
