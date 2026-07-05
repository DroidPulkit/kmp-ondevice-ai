package ai.kmp.ondevice.model

/**
 * Lifecycle of an on-device model — map directly to UI sealed states.
 */
sealed class ModelStatus {
    data object Unloaded : ModelStatus()

    data class Loading(
        val progress: Float? = null,
    ) : ModelStatus()

    data object Ready : ModelStatus()

    data class Failed(
        val message: String,
        val cause: Throwable? = null,
    ) : ModelStatus()
}

/**
 * Descriptor for a model artifact (path, asset name, remote URL, etc.).
 */
data class ModelDescriptor(
    val id: String,
    val displayName: String = id,
    /**
     * Platform-agnostic location hint.
     * Android: absolute file path or asset path (e.g. `models/foo.tflite`).
     * iOS: bundle resource name or file URL path (see iOS backend docs).
     */
    val location: String,
    val format: ModelFormat = ModelFormat.Tflite,
    val metadata: Map<String, String> = emptyMap(),
)

enum class ModelFormat {
    /** TensorFlow Lite — primary Android backend. */
    Tflite,

    /** Apple Core ML package (.mlmodel / .mlmodelc). */
    CoreMl,

    /** Apple MLX / MLX Swift weights (exploratory iOS path). */
    Mlx,

    /** Generic float tensor model for tests / stubs. */
    Generic,
}
