package com.example.circular24htimer.data.settings

import com.example.circular24htimer.core.model.CompletionOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl : SettingsRepository {
    private val state = MutableStateFlow(CompletionOptions())
    override val options = state.asStateFlow()

    override suspend fun update(options: CompletionOptions) {
        state.value = options
    }
}
