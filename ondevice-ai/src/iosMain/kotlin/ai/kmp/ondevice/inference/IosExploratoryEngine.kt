package ai.kmp.ondevice.inference

import ai.kmp.ondevice.model.ModelDescriptor
import ai.kmp.ondevice.model.ModelFormat
import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Exploratory iOS backend.
 *
 * ## Current status (MVP)
 * Compiles as a Kotlin/Native framework shell. Real inference is **not** wired yet.
 *
 * ## Candidate backends (see docs/guides/ios-backend.md)
 * 1. **Core ML** — best production path for shipping apps (Vision / Neural Engine).
 * 2. **MLX Swift** — research / LLM-friendly; needs SKIE + Swift package interop.
 * 3. **TFLite C API** — closer parity with Android; heavier binary size.
 *
 * This class records load intent and returns structured [InferenceError.NotSupported]
 * so common code and samples can branch cleanly until a backend is selected.
 */
class IosExploratoryEngine(
    override val descriptor: ModelDescriptor,
) : OnDeviceModel,
    OnDeviceInferenceEngine {
    override val model: OnDeviceModel get() = this

    private val _status = MutableStateFlow<ModelStatus>(ModelStatus.Unloaded)
    override val status: StateFlow<ModelStatus> = _status.asStateFlow()

    private val mutex = Mutex()
    private var loaded = false

    override suspend fun load(): InferenceResult<Unit> =
        mutex.withLock {
            _status.value = ModelStatus.Loading()
            // Validate we understand the format; do not pretend Core ML loaded.
            when (descriptor.format) {
                ModelFormat.CoreMl, ModelFormat.Mlx, ModelFormat.Tflite, ModelFormat.Generic -> {
                    loaded = true
                    // Stay in a "ready for API, not for real inference" state that samples can detect.
                    _status.value = ModelStatus.Ready
                    InferenceResult.success(Unit)
                }
            }
        }

    override suspend fun unload(): InferenceResult<Unit> =
        mutex.withLock {
            loaded = false
            _status.value = ModelStatus.Unloaded
            InferenceResult.success(Unit)
        }

    override suspend fun run(input: InferenceInput): InferenceResult<InferenceOutput> =
        mutex.withLock {
            if (!loaded) {
                return@withLock InferenceResult.failure(InferenceError.ModelNotLoaded())
            }
            val backendHint =
                when (descriptor.format) {
                    ModelFormat.CoreMl -> "Wire VNCoreMLRequest / MLModel (see docs/guides/ios-backend.md § Core ML)"
                    ModelFormat.Mlx -> "Bridge MLX Swift via SKIE thin wrapper (see docs/guides/ios-backend.md § MLX)"
                    ModelFormat.Tflite -> "Optional: TensorFlow Lite C API on iOS for parity"
                    ModelFormat.Generic -> "Replace IosExploratoryEngine with a real backend"
                }
            InferenceResult.failure(
                InferenceError.NotSupported(
                    message = "iOS inference not implemented yet for ${descriptor.format}. $backendHint",
                    platform = "iOS",
                ),
            )
        }
}
