# Flow — Support message triage (product)

**Story:** [Northline scenario](../design/scenario.md)

Classify help-chat text **on device** before any network ticket (privacy + offline).

## Actors

| Role | Responsibility |
|------|----------------|
| Product | Define actions for Negative vs Positive |
| App engineer | Wire `MessageTriage` into chat screen |
| Library | Engine + sealed results + optional helper |

## Sequence

```text
User types message
    → ViewModel calls SupportTriageRepository.classify(text)
        → MessageTriage.classify(text)
            → load if needed
            → engine.run(Text)
            → map scores → TriageLabel
        → InferenceResult
    → UI: fraud shortcuts | soft route | error
    → (optional) only then POST ticket to backend
```

## Code sketch

```kotlin
class SupportTriageRepository(
    private val triage: MessageTriage,
) {
    suspend fun classify(text: String) = triage.classify(text)
}

// ViewModel
fun onSend(text: String) {
    viewModelScope.launch {
        ui = InferenceUiState.Loading
        ui = repo.classify(text).toUiState()
    }
}
```

## Model

Official TF word-vec classifier works as a **stand-in** for urgency/sentiment.  
Swap the `.tflite` later; keep the repository API.

## Why not cloud classification first?

Legal/privacy: free text may be PII. On-device first-pass never leaves the phone until the user submits a structured ticket.
