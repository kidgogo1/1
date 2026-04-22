package com.example.circular24htimer.di

import android.content.ComponentName
import android.content.Context
import com.example.circular24htimer.data.settings.SettingsRepository
import com.example.circular24htimer.data.settings.SettingsRepositoryImpl
import com.example.circular24htimer.data.system.audio.AudioControllerImpl
import com.example.circular24htimer.data.system.device.DeviceLockControllerImpl
import com.example.circular24htimer.data.system.device.TimerDeviceAdminReceiver
import com.example.circular24htimer.data.system.media.ExternalMediaControllerImpl
import com.example.circular24htimer.domain.completion.action.CompletionActionOrchestrator
import com.example.circular24htimer.domain.completion.action.FadeVolumeAction
import com.example.circular24htimer.domain.completion.action.LockScreenAction
import com.example.circular24htimer.domain.completion.action.PauseExternalMediaAction
import com.example.circular24htimer.domain.timer.engine.TimerEngine
import com.example.circular24htimer.domain.timer.mapper.AngleTimeMapper
import com.example.circular24htimer.presentation.timer.TimerViewModel

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val settingsRepository: SettingsRepository = SettingsRepositoryImpl()
    private val timerEngine = TimerEngine()
    private val angleTimeMapper = AngleTimeMapper()
    private val orchestrator = CompletionActionOrchestrator()

    private val lockController = DeviceLockControllerImpl(
        appContext,
        ComponentName(appContext, TimerDeviceAdminReceiver::class.java)
    )

    private val fadeAction = FadeVolumeAction(AudioControllerImpl(appContext))
    private val lockAction = LockScreenAction(lockController)
    private val pauseAction = PauseExternalMediaAction(ExternalMediaControllerImpl(appContext))

    fun provideTimerViewModel(): TimerViewModel = TimerViewModel(
        timerEngine = timerEngine,
        angleTimeMapper = angleTimeMapper,
        settingsRepository = settingsRepository,
        completionOrchestrator = orchestrator,
        fadeVolumeAction = fadeAction,
        lockScreenAction = lockAction,
        pauseExternalMediaAction = pauseAction,
        deviceLockController = lockController,
    )
}
