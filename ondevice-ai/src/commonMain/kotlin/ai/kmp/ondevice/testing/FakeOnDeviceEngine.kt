package ai.kmp.ondevice.testing

import ai.kmp.ondevice.inference.InferenceInput
import ai.kmp.ondevice.inference.InferenceOutput
import ai.kmp.ondevice.inference.LabelScore
import ai.kmp.ondevice.inference.OnDeviceInferenceEngine
import ai.kmp.ondevice.inference.OnDeviceModel
import ai.kmp.ondevice.model.ModelDescriptor
import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Deterministic engine for unit tests and repository tests — no native ML runtime.
 *
 * Production ViewModels/repositories should depend on [OnDeviceInferenceEngine]
 * so they can swap this fake for Android TFLite / iOS Core ML in integration tests.
 */
class FakeOnDeviceEngine(
    override val descriptor: ModelDescriptor =
        ModelDescriptor(
            id = "fake",
            location = "memory://fake",
        ),
    private val loadResult: InferenceResult<Unit> = InferenceResult.success(Unit),
    private val onText: (String) -> InferenceResult<InferenceOutput> = { text ->
        val negative =
            text.contains("crash", ignoreCase = true) ||
                text.contains("unauthorized", ignoreCase = true) ||
                text.contains("fraud", ignoreCase = true)
        val label = if (negative) "Negative" else "Positive"
        val other = if (negative) "Positive" else "Negative"
        InferenceResult.success(
            InferenceOutput.Classification(
                listOf(
                    LabelScore(label, 0.9f, 0),
                    LabelScore(other, 0.1f, 1),
                ),
            ),
        )
    },
    private val onTensor: (InferenceInput.Tensor) -> InferenceResult<InferenceOutput> = { tensor ->
        InferenceResult.success(
            InferenceOutput.Tensor(
                data = floatArrayOf(tensor.data.sum()),
                shape = intArrayOf(1, 1),
            ),
        )
    },
) : OnDeviceModel,
    OnDeviceInferenceEngine {
    override val model: OnDeviceModel get() = this

    private val _status = MutableStateFlow<ModelStatus>(ModelStatus.Unloaded)
    override val status: StateFlow<ModelStatus> = _status.asStateFlow()

    var loadCount: Int = 0
        private set
    var runCount: Int = 0
        private set

    override suspend fun load(): InferenceResult<Unit> {
        loadCount++
        return when (val result = loadResult) {
            is InferenceResult.Success -> {
                _status.value = ModelStatus.Ready
                result
            }
            is InferenceResult.Failure -> {
                _status.value = ModelStatus.Failed(result.error.message)
                result
            }
        }
    }

    override suspend fun unload(): InferenceResult<Unit> {
        _status.value = ModelStatus.Unloaded
        return InferenceResult.success(Unit)
    }

    override suspend fun run(input: InferenceInput): InferenceResult<InferenceOutput> {
        if (_status.value !is ModelStatus.Ready) {
            return InferenceResult.failure(InferenceError.ModelNotLoaded())
        }
        runCount++
        return when (input) {
            is InferenceInput.Text -> onText(input.text)
            is InferenceInput.Tensor -> onTensor(input)
            is InferenceInput.ImageBytes ->
                InferenceResult.failure(
                    InferenceError.NotSupported("Fake engine does not run ImageBytes", platform = "fake"),
                )
        }
    }
}
