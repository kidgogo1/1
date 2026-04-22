package com.example.circular24htimer.core.util

import kotlin.time.Duration

object TimeFormatter {
    fun toHhMmSs(duration: Duration): String {
        val totalSeconds = duration.inWholeSeconds.coerceAtLeast(0)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}
