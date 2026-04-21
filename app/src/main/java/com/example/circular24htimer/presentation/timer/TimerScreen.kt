package com.example.circular24htimer.presentation.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("24시간 원형 타이머", style = MaterialTheme.typography.headlineSmall)

        Circular24hTimer(
            modifier = Modifier.padding(top = 12.dp),
            angle = state.ringAngle,
            onAngleChanged = { viewModel.onIntent(TimerUiIntent.DragChanged(it)) },
        )

        Text("설정 시간: ${TimeFormatter.toHhMmSs(state.selectedDuration)}")
        Text("남은 시간: ${TimeFormatter.toHhMmSs(state.remainingDuration)}")
        Text("상태: ${state.status.toKoreanLabel()}")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Start) }, modifier = Modifier.weight(1f)) { Text("시작") }
            Button(onClick = {
                if (state.status == TimerStatus.Running) viewModel.onIntent(TimerUiIntent.Pause)
                else viewModel.onIntent(TimerUiIntent.Resume)
            }, modifier = Modifier.weight(1f)) {
                Text(if (state.status == TimerStatus.Running) "일시정지" else "재개")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Cancel) }, modifier = Modifier.weight(1f)) { Text("취소") }
            Button(onClick = { viewModel.onIntent(TimerUiIntent.Reset) }, modifier = Modifier.weight(1f)) { Text("초기화") }
        }

        ToggleRow(
            title = "종료 시 볼륨 서서히 줄이기",
            checked = state.options.fadeVolumeEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.ToggleFadeVolume(it)) },
        )
        ToggleRow(
            title = "종료 시 화면 잠금",
            checked = state.options.lockScreenEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.ToggleLockScreen(it)) },
        )
        ToggleRow(
            title = "종료 시 외부 미디어 일시정지",
            checked = state.options.pauseExternalMediaEnabled,
            onCheckedChange = { viewModel.onIntent(TimerUiIntent.TogglePauseExternalMedia(it)) },
        )
    }
}

private fun TimerStatus.toKoreanLabel(): String = when (this) {
    TimerStatus.Idle -> "대기"
    TimerStatus.Running -> "실행 중"
    TimerStatus.Paused -> "일시정지"
    TimerStatus.Finished -> "완료"
    TimerStatus.Canceled -> "취소됨"
}
