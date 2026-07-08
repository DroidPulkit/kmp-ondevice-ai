package ai.kmp.ondevice.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.kmp.ondevice.inference.OnDeviceAi
import ai.kmp.ondevice.model.ModelDescriptor
import ai.kmp.ondevice.model.ModelFormat
import ai.kmp.ondevice.result.InferenceResult
import ai.kmp.ondevice.triage.MessageTriage
import ai.kmp.ondevice.triage.TriageLabel
import ai.kmp.ondevice.ui.toTriageUiMessage
import kotlinx.coroutines.launch

/**
 * Northline-style demo: on-device message triage via official TF text classification model
 * and the shared [MessageTriage] repository helper.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    SampleScreen()
                }
            }
        }
    }
}

private const val TEXT_CLASSIFIER_ASSET = "models/text_classification.tflite"

private val demoPhrases = listOf(
    "Unauthorized charge, lock my card.",
    "Thanks, the refund worked perfectly.",
    "The app crashed and charged me twice.",
)

@Composable
private fun SampleScreen() {
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf(demoPhrases.first()) }
    var log by remember {
        mutableStateOf(
            "Backend: ${OnDeviceAi.backendName()}\n" +
                "Model: $TEXT_CLASSIFIER_ASSET\n" +
                "API: MessageTriage → OnDeviceInferenceEngine",
        )
    }

    val triage = remember {
        val engine = OnDeviceAi.createEngine(
            ModelDescriptor(
                id = "text_classification_wordvec",
                displayName = "Text classification (average word vec)",
                location = TEXT_CLASSIFIER_ASSET,
                format = ModelFormat.Tflite,
                metadata = mapOf(
                    "task" to "text_classification",
                    "labels" to "Negative,Positive",
                ),
            ),
        )
        MessageTriage(engine)
    }

    Column(
        modifier = Modifier
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("On-device message triage", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Shared KMP · MessageTriage · sealed InferenceResult",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Support message") },
            minLines = 2,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            demoPhrases.forEach { phrase ->
                TextButton(onClick = { message = phrase }) {
                    Text(
                        phrase.take(18) + if (phrase.length > 18) "…" else "",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        Button(
            onClick = {
                scope.launch {
                    log = when (val r = triage.ensureLoaded()) {
                        is InferenceResult.Success -> "Model loaded. Ready to triage."
                        is InferenceResult.Failure -> "Load failed: ${r.error.message}"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Load model")
        }

        Button(
            onClick = {
                scope.launch {
                    val result = triage.classify(message)
                    log = buildString {
                        appendLine(result.toTriageUiMessage())
                        val value = result.getOrNull()
                        if (value != null) {
                            appendLine()
                            appendLine("Scores:")
                            value.scores.forEach { s ->
                                appendLine("  ${s.label}: ${"%.1f".format(s.score * 100)}%")
                            }
                            appendLine()
                            appendLine(
                                when (value.label) {
                                    TriageLabel.Negative -> "→ Product: fraud / support shortcuts"
                                    TriageLabel.Positive -> "→ Product: soft routing"
                                    TriageLabel.Unknown -> "→ Product: fallback human queue"
                                },
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Triage on device")
        }

        Text(log, style = MaterialTheme.typography.bodyMedium)
    }
}
