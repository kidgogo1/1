package com.example.circular24htimer.data.settings

import com.example.circular24htimer.core.model.CompletionOptions
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val options: Flow<CompletionOptions>
    suspend fun update(options: CompletionOptions)
}
