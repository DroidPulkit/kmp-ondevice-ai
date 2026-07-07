package ai.kmp.ondevice.ui

import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import ai.kmp.ondevice.triage.TriageLabel
import ai.kmp.ondevice.triage.TriageResult
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class InferenceUiStateTest {
    @Test
    fun result_to_ui_state() {
        assertIs<InferenceUiState.Ready<*>>(InferenceResult.success(1).toUiState())
        assertIs<InferenceUiState.Error>(
            InferenceResult.failure(InferenceError.Cancelled()).toUiState(),
        )
    }

    @Test
    fun model_status_to_load_ui() {
        assertIs<InferenceUiState.Idle>(ModelStatus.Unloaded.toLoadUiState())
        assertIs<InferenceUiState.Loading>(ModelStatus.Loading(0.5f).toLoadUiState())
        assertIs<InferenceUiState.Ready<*>>(ModelStatus.Ready.toLoadUiState())
        assertIs<InferenceUiState.Error>(ModelStatus.Failed("boom").toLoadUiState())
    }

    @Test
    fun triage_message_negative() {
        val msg =
            InferenceResult
                .success(
                    TriageResult(TriageLabel.Negative, 0.91f, emptyList()),
                ).toTriageUiMessage()
        assertTrue(msg.contains("Negative"))
        assertTrue(msg.contains("fraud") || msg.contains("support"))
    }

    @Test
    fun triage_message_failure() {
        val msg = InferenceResult.failure(InferenceError.Backend("x")).toTriageUiMessage()
        assertTrue(msg.contains("failed", ignoreCase = true))
    }
}
