package com.example.circular24htimer.presentation.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.circular24htimer.core.model.TimerStatus
import com.example.circular24htimer.core.util.TimeFormatter
import com.example.circular24htimer.presentation.common.components.ToggleRow
import com.example.circular24htimer.presentation.timer.components.Circular24hTimer

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("24h Circular Timer", style = MaterialTheme.typography.headlineSmall)

        Circular24hTimer(
            angle = state.ringAngle,
            onAngleChanged = { viewModel.onIntent(TimerUiIntent.DragChanged(it)) },
        )

        Text("Selected: ${TimeFormatter.toHhMmSs(state.selectedDuration)}")
        Text("Remaining: ${TimeFormatter.toHhMmSs(state.remainingDuration)}")
        Text("Status: ${state.status}")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Start) }, modifier = Modifier.weight(1f)) { Text("Start") }
            Button(onClick = {
                if (state.status == TimerStatus.Running) viewModel.onIntent(TimerUiIntent.Pause)
                else viewModel.onIntent(TimerUiIntent.Resume)
            }, modifier = Modifier.weight(1f)) {
                Text(if (state.status == TimerStatus.Running) "Pause" else "Resume")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Cancel) }, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Reset) }, modifier = Modifier.weight(1f)) { Text("Reset") }
        }

        ToggleRow(
            title = "Fade volume on completion",
            checked = state.options.fadeVolumeEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.ToggleFadeVolume(it)) },
        )
        ToggleRow(
            title = "Lock screen on completion",
            checked = state.options.lockScreenEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.ToggleLockScreen(it)) },
        )
        ToggleRow(
            title = "Pause external media",
            checked = state.options.pauseExternalMediaEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.TogglePauseExternalMedia(it)) },
        )
    }
}
