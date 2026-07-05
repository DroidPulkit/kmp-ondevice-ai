package ai.kmp.ondevice.triage

import ai.kmp.ondevice.inference.InferenceInput
import ai.kmp.ondevice.inference.InferenceOutput
import ai.kmp.ondevice.inference.LabelScore
import ai.kmp.ondevice.inference.OnDeviceInferenceEngine
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult

/**
 * Domain-level triage label for the Northline-style support flow.
 * Map from model-specific strings (Negative/Positive) into product language.
 */
enum class TriageLabel {
    Negative,
    Positive,
    Unknown,
}

data class TriageResult(
    val label: TriageLabel,
    val confidence: Float,
    val scores: List<LabelScore>,
)

/**
 * Repository-shaped API your ViewModel should call — not the raw engine.
 *
 * ```kotlin
 * class SupportTriageRepository(
 *     private val engine: OnDeviceInferenceEngine,
 * ) {
 *     private val triage = MessageTriage(engine)
 *     suspend fun classify(text: String) = triage.classify(text)
 * }
 * ```
 */
class MessageTriage(
    private val engine: OnDeviceInferenceEngine,
) {
    suspend fun ensureLoaded(): InferenceResult<Unit> =
        when (engine.model.status.value) {
            is ai.kmp.ondevice.model.ModelStatus.Ready -> InferenceResult.success(Unit)
            else -> engine.model.load()
        }

    suspend fun classify(text: String): InferenceResult<TriageResult> {
        if (text.isBlank()) {
            return InferenceResult.failure(InferenceError.InvalidInput("Text input is blank"))
        }
        val loaded = ensureLoaded()
        if (loaded is InferenceResult.Failure) return loaded

        return when (val raw = engine.run(InferenceInput.Text(text))) {
            is InferenceResult.Failure -> raw
            is InferenceResult.Success -> mapOutput(raw.value)
        }
    }

    private fun mapOutput(output: InferenceOutput): InferenceResult<TriageResult> {
        val scores =
            when (output) {
                is InferenceOutput.Classification -> output.scores
                else -> return InferenceResult.failure(
                    InferenceError.InvalidInput("Expected Classification output, got ${output::class.simpleName}"),
                )
            }
        if (scores.isEmpty()) {
            return InferenceResult.failure(InferenceError.InvalidInput("Empty classification scores"))
        }
        val top = scores.maxBy { it.score }
        val label =
            when (top.label.lowercase()) {
                "negative" -> TriageLabel.Negative
                "positive" -> TriageLabel.Positive
                else -> TriageLabel.Unknown
            }
        return InferenceResult.success(
            TriageResult(label = label, confidence = top.score, scores = scores),
        )
    }
}
