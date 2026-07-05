package ai.kmp.ondevice.preprocess

import ai.kmp.ondevice.inference.InferenceInput

/**
 * Lightweight image → tensor helpers for vision models (MobileNet-style NHWC float32).
 * Does not decode JPEG/PNG; callers pass raw RGB (or RGBA) bytes.
 */
object ImagePreprocess {
    /**
     * Convert tightly packed RGB bytes (size = width * height * 3) to a float tensor
     * in NHWC layout with values in \[0, 1\].
     */
    fun rgbBytesToNhwcFloat01(
        bytes: ByteArray,
        width: Int,
        height: Int,
        channels: Int = 3,
    ): InferenceInput.Tensor {
        require(channels == 3 || channels == 4) { "channels must be 3 (RGB) or 4 (RGBA)" }
        require(width > 0 && height > 0)
        val expected = width * height * channels
        require(bytes.size >= expected) {
            "bytes.size=${bytes.size} < width*height*channels=$expected"
        }
        val out = FloatArray(width * height * 3)
        var si = 0
        var di = 0
        val pixelCount = width * height
        repeat(pixelCount) {
            out[di++] = (bytes[si].toInt() and 0xFF) / 255f
            out[di++] = (bytes[si + 1].toInt() and 0xFF) / 255f
            out[di++] = (bytes[si + 2].toInt() and 0xFF) / 255f
            si += channels
        }
        return InferenceInput.Tensor(
            data = out,
            shape = intArrayOf(1, height, width, 3),
            name = "image",
        )
    }

    /**
     * Same as [rgbBytesToNhwcFloat01] but scales to \[-1, 1\] (common MobileNet convention).
     */
    fun rgbBytesToNhwcFloatMinusOneOne(
        bytes: ByteArray,
        width: Int,
        height: Int,
        channels: Int = 3,
    ): InferenceInput.Tensor {
        val zeroOne = rgbBytesToNhwcFloat01(bytes, width, height, channels)
        val scaled = FloatArray(zeroOne.data.size) { i -> zeroOne.data[i] * 2f - 1f }
        return zeroOne.copy(data = scaled)
    }

    /**
     * Wrap [InferenceInput.ImageBytes] into a float tensor for engines that only accept tensors.
     */
    fun imageBytesToTensor(
        image: InferenceInput.ImageBytes,
        range: NormalizeRange = NormalizeRange.ZeroToOne,
    ): InferenceInput.Tensor =
        when (range) {
            NormalizeRange.ZeroToOne ->
                rgbBytesToNhwcFloat01(image.bytes, image.width, image.height, image.channels)
            NormalizeRange.MinusOneToOne ->
                rgbBytesToNhwcFloatMinusOneOne(image.bytes, image.width, image.height, image.channels)
        }
}

enum class NormalizeRange {
    ZeroToOne,
    MinusOneToOne,
}
