package ai.kmp.ondevice.inference

import ai.kmp.ondevice.model.ModelDescriptor

actual object OnDeviceAi {
    actual fun createEngine(descriptor: ModelDescriptor): OnDeviceInferenceEngine = IosExploratoryEngine(descriptor)

    actual fun backendName(): String = "iOS/Exploratory (Core ML & MLX planned)"
}
