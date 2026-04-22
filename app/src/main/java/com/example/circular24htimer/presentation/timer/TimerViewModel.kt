package com.example.circular24htimer.presentation.timer

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.circular24htimer.core.model.TimerStatus
import com.example.circular24htimer.data.settings.SettingsRepository
import com.example.circular24htimer.data.system.device.DeviceLockController
import com.example.circular24htimer.domain.completion.action.ActionResult
import com.example.circular24htimer.domain.completion.action.CompletionActionOrchestrator
import com.example.circular24htimer.domain.completion.action.FadeVolumeAction
import com.example.circular24htimer.domain.completion.action.LockScreenAction
import com.example.circular24htimer.domain.completion.action.PauseExternalMediaAction
import com.example.circular24htimer.domain.timer.engine.TimerEngine
import com.example.circular24htimer.domain.timer.mapper.AngleTimeMapper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration

class TimerViewModel(
    private val timerEngine: TimerEngine,
    private val angleTimeMapper: AngleTimeMapper,
    private val settingsRepository: SettingsRepository,
    private val completionOrchestrator: CompletionActionOrchestrator,
    private val fadeVolumeAction: FadeVolumeAction,
    private val lockScreenAction: LockScreenAction,
    private val pauseExternalMediaAction: PauseExternalMediaAction,
    private val deviceLockController: DeviceLockController,
) : ViewModel() {
    private val baseState = MutableStateFlow(TimerUiState())
    private val _adminRequestIntent = MutableSharedFlow<Intent>(extraBufferCapacity = 1)
    val adminRequestIntent = _adminRequestIntent.asSharedFlow()

    val uiState: StateFlow<TimerUiState> = combine(
        baseState,
        timerEngine.remaining,
        settingsRepository.options,
    ) { state, remaining, options ->
        state.copy(
            remainingDuration = remaining,
            options = options,
            canLockScreenNow = deviceLockController.canLockNow(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimerUiState())

    fun onIntent(intent: TimerUiIntent) {
        when (intent) {
            is TimerUiIntent.DragChanged -> onDragChanged(intent.angle)
            TimerUiIntent.Start -> start()
            TimerUiIntent.Pause -> pause()
            TimerUiIntent.Resume -> resume()
            TimerUiIntent.Cancel -> cancel()
            TimerUiIntent.Reset -> reset()
            is TimerUiIntent.ToggleFadeVolume -> updateOptions { copy(fadeVolumeEnabled = intent.enabled) }
            is TimerUiIntent.ToggleLockScreen -> onToggleLockScreen(intent.enabled)
            is TimerUiIntent.TogglePauseExternalMedia -> updateOptions { copy(pauseExternalMediaEnabled = intent.enabled) }
            TimerUiIntent.RequestEnableDeviceAdmin -> requestEnableDeviceAdmin()
            TimerUiIntent.ClearInfoMessage -> clearInfoMessage()
        }
    }

    fun refreshDeviceAdminState() {
        baseState.value = baseState.value.copy(canLockScreenNow = deviceLockController.canLockNow())
    }

    private fun onDragChanged(angle: Float) {
        if (baseState.value.status == TimerStatus.Running) return
        val duration = angleTimeMapper.angleToDuration(angle)
        baseState.value = baseState.value.copy(
            ringAngle = angle,
            selectedDuration = duration,
            remainingDuration = duration,
            status = TimerStatus.Idle,
        )
    }

    private fun start() {
        val selected = baseState.value.selectedDuration
        if (selected == Duration.ZERO) {
            baseState.value = baseState.value.copy(infoMessage = "0시간은 시작할 수 없습니다.")
            return
        }
        baseState.value = baseState.value.copy(status = TimerStatus.Running)
        timerEngine.start(viewModelScope, selected) {
            viewModelScope.launch { onFinished() }
        }
    }

    private suspend fun onFinished() {
        baseState.value = baseState.value.copy(status = TimerStatus.Finished)
        val options = uiState.value.options
        val actions = buildList {
            if (options.fadeVolumeEnabled) add(fadeVolumeAction)
            if (options.lockScreenEnabled) add(lockScreenAction)
            if (options.pauseExternalMediaEnabled) add(pauseExternalMediaAction)
        }
        val results = completionOrchestrator.execute(actions)
        val messages = results.mapNotNull { (_, result) ->
            when (result) {
                ActionResult.Success -> null
                is ActionResult.NotAvailable -> result.reason
                is ActionResult.Failed -> result.message
            }
        }
        if (messages.isNotEmpty()) {
            baseState.value = baseState.value.copy(infoMessage = messages.joinToString("\n"))
        }
    }

    private fun pause() {
        timerEngine.pause()
        baseState.value = baseState.value.copy(status = TimerStatus.Paused)
    }

    private fun resume() {
        val remaining = uiState.value.remainingDuration
        if (remaining == Duration.ZERO) return
        baseState.value = baseState.value.copy(status = TimerStatus.Running)
        timerEngine.start(viewModelScope, remaining) {
            viewModelScope.launch { onFinished() }
        }
    }

    private fun cancel() {
        timerEngine.cancel()
        baseState.value = baseState.value.copy(status = TimerStatus.Canceled, remainingDuration = Duration.ZERO)
    }

    private fun reset() {
        timerEngine.cancel()
        baseState.value = TimerUiState(canLockScreenNow = deviceLockController.canLockNow())
    }

    private fun onToggleLockScreen(enabled: Boolean) {
        updateOptions { copy(lockScreenEnabled = enabled) }
        if (enabled && !deviceLockController.canLockNow()) {
            baseState.value = baseState.value.copy(
                infoMessage = "화면 잠금을 사용하려면 기기 관리자 권한을 먼저 활성화해야 합니다."
            )
        }
    }

    private fun requestEnableDeviceAdmin() {
        viewModelScope.launch {
            _adminRequestIntent.emit(deviceLockController.createEnableAdminIntent())
        }
    }

    private fun clearInfoMessage() {
        baseState.value = baseState.value.copy(infoMessage = null)
    }

    private fun updateOptions(transform: com.example.circular24htimer.core.model.CompletionOptions.() -> com.example.circular24htimer.core.model.CompletionOptions) {
        viewModelScope.launch {
            settingsRepository.update(uiState.value.options.transform())
            refreshDeviceAdminState()
        }
    }
}
