# API — Message triage helper

Opinionated **domain** helper for text classification models (Northline-style support triage).  
Sits *above* the engine so ViewModels don’t parse raw `Classification` scores.

## Types

```kotlin
enum class TriageLabel { Negative, Positive, Unknown }

data class TriageResult(
    val label: TriageLabel,
    val confidence: Float,
    val scores: List<LabelScore>,
)

class MessageTriage(engine: OnDeviceInferenceEngine)
```

## Methods

| Method | Behavior |
|--------|----------|
| `ensureLoaded()` | `load()` if not `Ready` |
| `classify(text)` | ensure loaded → `run(Text)` → map labels to `TriageLabel` |

Label mapping is case-insensitive on model strings `"Negative"` / `"Positive"`.

## Example

```kotlin
val triage = MessageTriage(engine)
when (val r = triage.classify(userMessage)) {
    is InferenceResult.Success -> when (r.value.label) {
        TriageLabel.Negative -> offerFraudShortcuts()
        TriageLabel.Positive -> softRoute()
        TriageLabel.Unknown -> humanQueue()
    }
    is InferenceResult.Failure -> show(r.error.message)
}
```

Prefer this for the demo classifier; use raw `engine.run` for custom models.
