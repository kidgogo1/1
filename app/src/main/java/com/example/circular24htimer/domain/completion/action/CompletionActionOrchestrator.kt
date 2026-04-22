package com.example.circular24htimer.domain.completion.action

class CompletionActionOrchestrator {
    suspend fun execute(actions: List<TimerCompletionAction>): List<Pair<String, ActionResult>> {
        return actions.map { action ->
            val result = if (action.isAvailable()) action.run() else ActionResult.NotAvailable("Not available")
            action.id to result
        }
    }
}
