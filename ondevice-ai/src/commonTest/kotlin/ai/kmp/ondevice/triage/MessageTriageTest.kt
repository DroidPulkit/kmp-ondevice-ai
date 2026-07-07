package ai.kmp.ondevice.triage

import ai.kmp.ondevice.inference.InferenceOutput
import ai.kmp.ondevice.inference.LabelScore
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import ai.kmp.ondevice.testing.FakeOnDeviceEngine
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class MessageTriageTest {
    @Test
    fun classifies_negative_support_message() =
        runTest {
            val engine = FakeOnDeviceEngine()
            val triage = MessageTriage(engine)
            val result = triage.classify("Unauthorized charge, lock my card.")
            assertTrue(result.isSuccess)
            assertEquals(TriageLabel.Negative, result.getOrNull()?.label)
            assertEquals(1, engine.loadCount)
            assertEquals(1, engine.runCount)
        }

    @Test
    fun classifies_positive_message() =
        runTest {
            val triage = MessageTriage(FakeOnDeviceEngine())
            val result = triage.classify("Thanks, the refund worked perfectly.")
            assertTrue(result.isSuccess)
            assertEquals(TriageLabel.Positive, result.getOrNull()?.label)
        }

    @Test
    fun reuses_loaded_model() =
        runTest {
            val engine = FakeOnDeviceEngine()
            val triage = MessageTriage(engine)
            triage.classify("hello")
            triage.classify("world")
            assertEquals(1, engine.loadCount)
            assertEquals(2, engine.runCount)
        }

    @Test
    fun blank_text_is_invalid_input() =
        runTest {
            val engine = FakeOnDeviceEngine()
            val result = MessageTriage(engine).classify("   ")
            assertTrue(result.isFailure)
            assertIs<InferenceError.InvalidInput>(result.errorOrNull())
            assertEquals(0, engine.loadCount)
            assertEquals(0, engine.runCount)
        }

    @Test
    fun load_failure_surfaces_without_run() =
        runTest {
            val engine =
                FakeOnDeviceEngine(
                    loadResult = InferenceResult.failure(InferenceError.Backend("disk full")),
                )
            val result = MessageTriage(engine).classify("hello")
            assertTrue(result.isFailure)
            assertEquals("disk full", result.errorOrNull()?.message)
            assertEquals(1, engine.loadCount)
            assertEquals(0, engine.runCount)
        }

    @Test
    fun unknown_label_maps_to_unknown() =
        runTest {
            val engine =
                FakeOnDeviceEngine(
                    onText = {
                        InferenceResult.success(
                            InferenceOutput.Classification(
                                listOf(LabelScore("Urgent", 0.8f, 0)),
                            ),
                        )
                    },
                )
            val result = MessageTriage(engine).classify("something")
            assertTrue(result.isSuccess)
            assertEquals(TriageLabel.Unknown, result.getOrNull()?.label)
        }

    @Test
    fun non_classification_output_is_invalid() =
        runTest {
            val engine =
                FakeOnDeviceEngine(
                    onText = {
                        InferenceResult.success(InferenceOutput.Text("raw"))
                    },
                )
            val result = MessageTriage(engine).classify("hello")
            assertTrue(result.isFailure)
            assertIs<InferenceError.InvalidInput>(result.errorOrNull())
        }

    @Test
    fun empty_scores_is_invalid() =
        runTest {
            val engine =
                FakeOnDeviceEngine(
                    onText = {
                        InferenceResult.success(InferenceOutput.Classification(emptyList()))
                    },
                )
            val result = MessageTriage(engine).classify("hello")
            assertTrue(result.isFailure)
        }
}
