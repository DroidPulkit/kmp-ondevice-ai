# API — UI state helpers

## `InferenceUiState<T>`

| Variant | |
|---------|--|
| `Idle` | Nothing running |
| `Loading` | In flight |
| `Ready(value)` | Success payload |
| `Error(message, error?)` | Failure |

## Mappers

```kotlin
modelStatus.toLoadUiState(): InferenceUiState<Unit>
inferenceResult.toUiState(): InferenceUiState<T>
triageResult.toTriageUiMessage(): String
```

Use in ViewModels the same way you map network results to `UiState`.
