package com.example.circular24htimer.domain.completion.action

interface TimerCompletionAction {
    val id: String
    suspend fun isAvailable(): Boolean
    suspend fun run(): ActionResult
}

sealed interface ActionResult {
    data object Success : ActionResult
    data class NotAvailable(val reason: String) : ActionResult
    data class Failed(val message: String) : ActionResult
}
