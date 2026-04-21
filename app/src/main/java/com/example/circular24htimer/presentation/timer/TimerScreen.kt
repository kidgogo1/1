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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.circular24htimer.core.model.TimerStatus
import com.example.circular24htimer.core.util.TimeFormatter
import com.example.circular24htimer.presentation.common.components.ToggleRow
import com.example.circular24htimer.presentation.timer.components.Circular24hTimer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
) {
    val state by viewModel.uiState.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("24시간 원형 타이머") },
                actions = {
                    TextButton(onClick = { menuExpanded = true }) {
                        Text("메뉴")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("프리셋 (추가 예정)") },
                            onClick = { menuExpanded = false },
                        )
                        DropdownMenuItem(
                            text = { Text("반복 타이머 (추가 예정)") },
                            onClick = { menuExpanded = false },
                        )
                        DropdownMenuItem(
                            text = { Text("히스토리 (추가 예정)") },
                            onClick = { menuExpanded = false },
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Circular24hTimer(
                        modifier = Modifier.padding(top = 4.dp),
                        angle = state.ringAngle,
                        onAngleChanged = { viewModel.onIntent(TimerUiIntent.DragChanged(it)) },
                    )

                    Text("설정 시간: ${TimeFormatter.toHhMmSs(state.selectedDuration)}")
                    Text("남은 시간: ${TimeFormatter.toHhMmSs(state.remainingDuration)}")
                    Text("상태: ${state.status.toKoreanLabel()}")
                }
            }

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

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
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

            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    text = "메뉴에서 향후 기능(프리셋/반복/히스토리)을 확장할 수 있도록 구조를 준비했습니다.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun TimerStatus.toKoreanLabel(): String = when (this) {
    TimerStatus.Idle -> "대기"
    TimerStatus.Running -> "실행 중"
    TimerStatus.Paused -> "일시정지"
    TimerStatus.Finished -> "완료"
    TimerStatus.Canceled -> "취소됨"
}
