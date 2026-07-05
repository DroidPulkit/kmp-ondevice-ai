package ai.kmp.ondevice.inference

/**
 * Inputs accepted by [OnDeviceInferenceEngine].
 * Start with tensors + text; image helpers can wrap into [Tensor] on each platform.
 */
sealed class InferenceInput {
    data class Text(
        val text: String,
        val maxTokens: Int? = null,
    ) : InferenceInput()

    /**
     * Raw multi-dimensional float tensor (NCHW/NHWC is model-specific).
     */
    data class Tensor(
        val data: FloatArray,
        val shape: IntArray,
        val name: String? = null,
    ) : InferenceInput() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as Tensor
            return data.contentEquals(other.data) &&
                shape.contentEquals(other.shape) &&
                name == other.name
        }

        override fun hashCode(): Int {
            var result = data.contentHashCode()
            result = 31 * result + shape.contentHashCode()
            result = 31 * result + (name?.hashCode() ?: 0)
            return result
        }
    }

    data class ImageBytes(
        val bytes: ByteArray,
        val width: Int,
        val height: Int,
        val channels: Int = 3,
    ) : InferenceInput() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as ImageBytes
            return bytes.contentEquals(other.bytes) &&
                width == other.width &&
                height == other.height &&
                channels == other.channels
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = 31 * result + width
            result = 31 * result + height
            result = 31 * result + channels
            return result
        }
    }
}

sealed class InferenceOutput {
    data class Text(
        val text: String,
    ) : InferenceOutput()

    data class Classification(
        val scores: List<LabelScore>,
    ) : InferenceOutput()

    data class Embedding(
        val vector: FloatArray,
    ) : InferenceOutput() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            return vector.contentEquals((other as Embedding).vector)
        }

        override fun hashCode(): Int = vector.contentHashCode()
    }

    data class Tensor(
        val data: FloatArray,
        val shape: IntArray,
        val name: String? = null,
    ) : InferenceOutput() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as Tensor
            return data.contentEquals(other.data) &&
                shape.contentEquals(other.shape) &&
                name == other.name
        }

        override fun hashCode(): Int {
            var result = data.contentHashCode()
            result = 31 * result + shape.contentHashCode()
            result = 31 * result + (name?.hashCode() ?: 0)
            return result
        }
    }
}

data class LabelScore(
    val label: String,
    val score: Float,
    val index: Int = -1,
)
