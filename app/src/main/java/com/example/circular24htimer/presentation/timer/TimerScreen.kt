package com.example.circular24htimer.presentation.timer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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

    val adminPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshAccessibilityState()
    }

    LaunchedEffect(Unit) {
        viewModel.adminRequestIntent.collect { intent ->
            adminPermissionLauncher.launch(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { })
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
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.durationInput,
                        onValueChange = { viewModel.onIntent(TimerUiIntent.DurationInputChanged(it)) },
                        label = { Text("설정 시간 (HH:MM:SS)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = state.durationInputError != null,
                    )
                    state.durationInputError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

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
                Button(
                    onClick = { viewModel.onIntent(TimerUiIntent.PrimaryAction) },
                    modifier = Modifier.weight(1f),
                    enabled = state.status != TimerStatus.Running,
                ) {
                    Text(state.status.primaryButtonLabel())
                }
                if (state.status == TimerStatus.Running) {
                    Button(
                        onClick = { viewModel.onIntent(TimerUiIntent.Pause) },
                        modifier = Modifier.weight(1f)
                    ) { Text("일시정지") }
                }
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
                        title = "종료 시 화면 끄기",
                        checked = state.options.lockScreenEnabled,
                        onCheckedChange = { viewModel.onIntent(TimerUiIntent.ToggleLockScreen(it)) },
                    )
                    if (state.options.lockScreenEnabled && !state.canTurnScreenOffNow) {
                        Text(
                            text = "이 기능을 사용하려면 접근성 서비스 활성화 필요",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(
                            onClick = { viewModel.onIntent(TimerUiIntent.RequestAccessibilityPermission) }
                        ) {
                            Text("접근성 설정 열기")
                        }
                    }
                    ToggleRow(
                        title = "종료 시 외부 미디어 일시정지",
                        checked = state.options.pauseExternalMediaEnabled,
                        onCheckedChange = { viewModel.onIntent(TimerUiIntent.TogglePauseExternalMedia(it)) },
                    )
                }
            }

            state.infoMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = message, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { viewModel.onIntent(TimerUiIntent.ClearInfoMessage) }) {
                            Text("닫기")
                        }
                    }
                }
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

private fun TimerStatus.primaryButtonLabel(): String = when (this) {
    TimerStatus.Idle, TimerStatus.Canceled -> "시작"
    TimerStatus.Paused -> "재개"
    TimerStatus.Running -> "실행 중"
    TimerStatus.Finished -> "다시 시작"
}
