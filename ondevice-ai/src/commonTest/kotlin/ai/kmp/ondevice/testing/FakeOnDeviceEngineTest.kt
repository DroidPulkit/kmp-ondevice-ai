package ai.kmp.ondevice.testing

import ai.kmp.ondevice.inference.InferenceInput
import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FakeOnDeviceEngineTest {
    @Test
    fun run_before_load_returns_model_not_loaded() =
        runTest {
            val engine = FakeOnDeviceEngine()
            val result = engine.run(InferenceInput.Text("hi"))
            assertTrue(result.isFailure)
            assertIs<InferenceError.ModelNotLoaded>(result.errorOrNull())
            assertIs<ModelStatus.Unloaded>(engine.status.value)
        }

    @Test
    fun unload_then_run_requires_reload() =
        runTest {
            val engine = FakeOnDeviceEngine()
            engine.load()
            engine.unload()
            val result = engine.run(InferenceInput.Text("hi"))
            assertIs<InferenceError.ModelNotLoaded>(result.errorOrNull())
        }

    @Test
    fun image_bytes_not_supported() =
        runTest {
            val engine = FakeOnDeviceEngine()
            engine.load()
            val result =
                engine.run(
                    InferenceInput.ImageBytes(byteArrayOf(1, 2, 3), width = 1, height = 1),
                )
            assertIs<InferenceError.NotSupported>(result.errorOrNull())
        }

    @Test
    fun tensor_path_works_when_ready() =
        runTest {
            val engine = FakeOnDeviceEngine()
            engine.load()
            val result =
                engine.run(
                    InferenceInput.Tensor(floatArrayOf(1f, 2f, 3f), intArrayOf(1, 3)),
                )
            assertTrue(result.isSuccess)
        }
}
