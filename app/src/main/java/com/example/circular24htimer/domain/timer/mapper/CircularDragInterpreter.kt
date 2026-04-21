package com.example.circular24htimer.domain.timer.mapper

import androidx.compose.ui.geometry.Offset
import kotlin.math.atan2

class CircularDragInterpreter {
    fun offsetToAngle(center: Offset, pointer: Offset): Float {
        val dx = pointer.x - center.x
        val dy = pointer.y - center.y
        val radians = atan2(dy, dx)
        val degrees = Math.toDegrees(radians.toDouble()).toFloat()
        return (degrees + 90f + 360f) % 360f
    }
}
