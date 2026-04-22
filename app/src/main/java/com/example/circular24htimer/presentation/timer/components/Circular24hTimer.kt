package com.example.circular24htimer.presentation.timer.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.circular24htimer.domain.timer.mapper.CircularDragInterpreter
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private const val START_ANGLE = -90f

data class RingGeometry(
    val center: Offset,
    val radius: Float,
    val arcBounds: Rect,
)

private fun calculateRingGeometry(
    canvasSize: androidx.compose.ui.geometry.Size,
    strokeWidth: Float,
    markerRadius: Float,
): RingGeometry {
    val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
    val safeRadius = (canvasSize.minDimension - max(strokeWidth, markerRadius * 2f)) / 2f
    val arcBounds = Rect(
        left = center.x - safeRadius,
        top = center.y - safeRadius,
        right = center.x + safeRadius,
        bottom = center.y + safeRadius,
    )
    return RingGeometry(center = center, radius = safeRadius, arcBounds = arcBounds)
}

private fun polarToCartesian(center: Offset, radius: Float, angleDeg: Float): Offset {
    val rad = Math.toRadians(angleDeg.toDouble())
    return Offset(
        x = center.x + radius * cos(rad).toFloat(),
        y = center.y + radius * sin(rad).toFloat(),
    )
}

@Composable
fun Circular24hTimer(
    modifier: Modifier = Modifier,
    angle: Float,
    onAngleChanged: (Float) -> Unit,
) {
    val dragInterpreter = remember { CircularDragInterpreter() }

    Box(modifier = modifier.size(280.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, _ ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val computed = dragInterpreter.offsetToAngle(center, change.position)
                            onAngleChanged(computed)
                        }
                    )
                }
        ) {
            val strokeWidth = 24.dp.toPx()
            val markerRadius = 12.dp.toPx()
            val sweep = ((angle % 360f) + 360f) % 360f
            val geometry = calculateRingGeometry(size, strokeWidth, markerRadius)
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

            drawArc(
                color = Color(0x223F51B5),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = geometry.arcBounds.topLeft,
                size = geometry.arcBounds.size,
                style = Stroke(width = strokeWidth),
            )

            if (sweep > 0f) {
                drawArc(
                    color = Color(0xFF3F51B5),
                    startAngle = START_ANGLE,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = geometry.arcBounds.topLeft,
                    size = geometry.arcBounds.size,
                    style = stroke,
                )
            }

            val markerAngle = START_ANGLE + sweep
            val markerCenter = polarToCartesian(geometry.center, geometry.radius, markerAngle)
            drawCircle(
                color = Color(0xFF1A237E),
                radius = markerRadius,
                center = markerCenter,
            )
        }
    }
}
