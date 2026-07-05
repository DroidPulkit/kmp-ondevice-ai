package ai.kmp.ondevice.inference

import ai.kmp.ondevice.model.ModelDescriptor
import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceResult
import kotlinx.coroutines.flow.StateFlow

/**
 * Lifecycle-aware handle for a single on-device model artifact.
 */
interface OnDeviceModel {
    val descriptor: ModelDescriptor
    val status: StateFlow<ModelStatus>

    suspend fun load(): InferenceResult<Unit>

    suspend fun unload(): InferenceResult<Unit>
}

/**
 * Platform-unified inference entry point.
 *
 * Obtain via [OnDeviceAi.createEngine] from common code.
 */
interface OnDeviceInferenceEngine {
    val model: OnDeviceModel

    /**
     * Run a single inference. Implementations must be thread-safe or
     * serialize access (Android TFLite interpreter is not concurrent).
     */
    suspend fun run(input: InferenceInput): InferenceResult<InferenceOutput>

    /**
     * Convenience for raw float tensors (common TFLite path).
     */
    suspend fun runTensor(
        data: FloatArray,
        shape: IntArray,
        inputName: String? = null,
    ): InferenceResult<InferenceOutput> = run(InferenceInput.Tensor(data, shape, inputName))
}

/**
 * Factory / platform entry. Implemented with expect/actual.
 */
expect object OnDeviceAi {
    /**
     * Create an engine bound to [descriptor].
     * Does not load the model until [OnDeviceModel.load] is called.
     */
    fun createEngine(descriptor: ModelDescriptor): OnDeviceInferenceEngine

    /** Human-readable backend name for diagnostics / UI. */
    fun backendName(): String
}
