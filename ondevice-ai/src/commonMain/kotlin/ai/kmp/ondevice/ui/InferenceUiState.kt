package ai.kmp.ondevice.ui

import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import ai.kmp.ondevice.triage.TriageResult

/**
 * Presentation-friendly sealed state — map from [InferenceResult] / [ModelStatus]
 * the same way you map network `Result<Entity>` in production ViewModels.
 */
sealed class InferenceUiState<out T> {
    data object Idle : InferenceUiState<Nothing>()

    data object Loading : InferenceUiState<Nothing>()

    data class Ready<T>(
        val value: T,
    ) : InferenceUiState<T>()

    data class Error(
        val message: String,
        val error: InferenceError? = null,
    ) : InferenceUiState<Nothing>()
}

fun ModelStatus.toLoadUiState(): InferenceUiState<Unit> =
    when (this) {
        is ModelStatus.Unloaded -> InferenceUiState.Idle
        is ModelStatus.Loading -> InferenceUiState.Loading
        is ModelStatus.Ready -> InferenceUiState.Ready(Unit)
        is ModelStatus.Failed -> InferenceUiState.Error(message, null)
    }

fun <T> InferenceResult<T>.toUiState(): InferenceUiState<T> =
    when (this) {
        is InferenceResult.Success -> InferenceUiState.Ready(value)
        is InferenceResult.Failure -> InferenceUiState.Error(error.message, error)
    }

fun InferenceResult<TriageResult>.toTriageUiMessage(): String =
    when (this) {
        is InferenceResult.Success -> {
            val pct = (value.confidence * 100).toInt()
            when (value.label) {
                ai.kmp.ondevice.triage.TriageLabel.Negative ->
                    "Triage: Negative ($pct%) — offer fraud/support shortcuts"
                ai.kmp.ondevice.triage.TriageLabel.Positive ->
                    "Triage: Positive ($pct%) — soft routing"
                ai.kmp.ondevice.triage.TriageLabel.Unknown ->
                    "Triage: Unknown ($pct%) — ${value.scores.joinToString { it.label }}"
            }
        }
        is InferenceResult.Failure -> "Triage failed: ${error.message}"
    }
