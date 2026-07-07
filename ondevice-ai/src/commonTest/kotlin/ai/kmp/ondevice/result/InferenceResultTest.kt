package ai.kmp.ondevice.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InferenceResultTest {
    @Test
    fun map_transforms_success() {
        val result = InferenceResult.success(2).map { it * 3 }
        assertEquals(6, result.getOrNull())
    }

    @Test
    fun map_preserves_failure() {
        val err = InferenceError.InvalidInput("bad")
        val result: InferenceResult<Int> = InferenceResult.failure(err).map { 0 }
        assertTrue(result.isFailure)
        assertEquals("bad", result.errorOrNull()?.message)
    }

    @Test
    fun flatMap_chains_success() {
        val result =
            InferenceResult.success(2).flatMap { v ->
                InferenceResult.success(v + 10)
            }
        assertEquals(12, result.getOrNull())
    }

    @Test
    fun flatMap_short_circuits_on_failure() {
        val result: InferenceResult<Int> =
            InferenceResult
                .failure(InferenceError.Cancelled())
                .flatMap { InferenceResult.success(it) }
        assertTrue(result.isFailure)
        assertIs<InferenceError.Cancelled>(result.errorOrNull())
    }

    @Test
    fun flatMap_propagates_inner_failure() {
        val result =
            InferenceResult.success(1).flatMap {
                InferenceResult.failure(InferenceError.Backend("inner"))
            }
        assertTrue(result.isFailure)
        assertEquals("inner", result.errorOrNull()?.message)
    }

    @Test
    fun onSuccess_onFailure_side_effects() {
        var ok = 0
        var fail = 0
        InferenceResult.success(1).onSuccess { ok = it }.onFailure { fail++ }
        InferenceResult.failure(InferenceError.Cancelled()).onSuccess { ok = 99 }.onFailure { fail++ }
        assertEquals(1, ok)
        assertEquals(1, fail)
        assertNull(InferenceResult.failure(InferenceError.Cancelled()).getOrNull())
    }

    @Test
    fun companion_factories() {
        assertTrue(InferenceResult.success("x").isSuccess)
        assertTrue(InferenceResult.failure("msg").isFailure)
        assertTrue(InferenceResult.failure(InferenceError.ModelNotLoaded()).isFailure)
    }

    @Test
    fun error_types_have_messages() {
        assertEquals("Model is not loaded", InferenceError.ModelNotLoaded().message)
        assertTrue(InferenceError.NotSupported("nope", "Android").platform == "Android")
    }
}
