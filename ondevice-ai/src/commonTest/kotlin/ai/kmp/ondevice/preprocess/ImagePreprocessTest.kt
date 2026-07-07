package ai.kmp.ondevice.preprocess

import ai.kmp.ondevice.inference.InferenceInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ImagePreprocessTest {
    @Test
    fun rgb_to_nhwc_zero_one() {
        val bytes =
            byteArrayOf(
                0,
                0,
                0,
                255.toByte(),
                255.toByte(),
                255.toByte(),
            )
        val tensor = ImagePreprocess.rgbBytesToNhwcFloat01(bytes, width = 2, height = 1)
        assertEquals(listOf(1, 1, 2, 3), tensor.shape.toList())
        assertEquals(0f, tensor.data[0])
        assertEquals(1f, tensor.data[3], absoluteTolerance = 1e-5f)
    }

    @Test
    fun rgb_to_minus_one_one() {
        val bytes = byteArrayOf(255.toByte(), 255.toByte(), 255.toByte())
        val tensor = ImagePreprocess.rgbBytesToNhwcFloatMinusOneOne(bytes, 1, 1)
        assertEquals(1f, tensor.data[0], absoluteTolerance = 1e-5f)
    }

    @Test
    fun rgba_skips_alpha_channel() {
        val bytes = byteArrayOf(0, 0, 0, 255.toByte())
        val tensor = ImagePreprocess.rgbBytesToNhwcFloat01(bytes, 1, 1, channels = 4)
        assertEquals(3, tensor.data.size)
        assertEquals(0f, tensor.data[0])
    }

    @Test
    fun image_bytes_wrapper() {
        val image =
            InferenceInput.ImageBytes(
                bytes = byteArrayOf(0, 0, 0),
                width = 1,
                height = 1,
            )
        val tensor = ImagePreprocess.imageBytesToTensor(image, NormalizeRange.ZeroToOne)
        assertEquals(listOf(1, 1, 1, 3), tensor.shape.toList())
    }

    @Test
    fun rejects_short_buffer() {
        assertFailsWith<IllegalArgumentException> {
            ImagePreprocess.rgbBytesToNhwcFloat01(byteArrayOf(1, 2), 2, 2)
        }
    }

    @Test
    fun rejects_invalid_channels() {
        assertFailsWith<IllegalArgumentException> {
            ImagePreprocess.rgbBytesToNhwcFloat01(ByteArray(2), 1, 1, channels = 2)
        }
    }
}
