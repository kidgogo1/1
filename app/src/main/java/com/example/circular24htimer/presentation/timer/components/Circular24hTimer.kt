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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.circular24htimer.domain.timer.mapper.CircularDragInterpreter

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
            val stroke = 24.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            drawCircle(
                color = Color(0x223F51B5),
                radius = radius,
                style = Stroke(width = stroke)
            )
            drawArc(
                color = Color(0xFF3F51B5),
                startAngle = -90f,
                sweepAngle = angle,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val knobRadians = Math.toRadians((angle - 90f).toDouble())
            val knobCenter = Offset(
                x = center.x + radius * kotlin.math.cos(knobRadians).toFloat(),
                y = center.y + radius * kotlin.math.sin(knobRadians).toFloat(),
            )
            drawCircle(Color(0xFF1A237E), radius = 14.dp.toPx(), center = knobCenter)
        }
    }
}
