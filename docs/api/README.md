# Public API reference

Package root: `ai.kmp.ondevice.*`  
Version: **0.1.0** — API may evolve before 1.0; prefer sealed `when` exhaustiveness.

## Map

| Package | Types | Doc |
|---------|--------|-----|
| `inference` | `OnDeviceAi`, `OnDeviceInferenceEngine`, `OnDeviceModel`, `InferenceInput`, `InferenceOutput`, `LabelScore` | [engine.md](engine.md) · [io.md](io.md) |
| `model` | `ModelDescriptor`, `ModelFormat`, `ModelStatus` | [model.md](model.md) |
| `result` | `InferenceResult`, `InferenceError` | [results.md](results.md) |
| `triage` | `MessageTriage`, `TriageLabel`, `TriageResult` | [triage.md](triage.md) |
| `testing` | `FakeOnDeviceEngine` | [testing.md](testing.md) |
| `preprocess` | `ImagePreprocess`, `NormalizeRange` | [preprocess.md](preprocess.md) |
| `ui` | `InferenceUiState`, mappers | [ui.md](ui.md) |

## Stability notes (0.1)

- **Core engine + results** — intended long-term shape  
- **MessageTriage** — opinionated helper for text classification demos; safe to use, may grow  
- **iOS `OnDeviceAi`** — factory works; `run` may return `NotSupported` until backend lands  
- **ImagePreprocess** — pure Kotlin helpers; no decoder (you pass RGB bytes)

## Entry points

```kotlin
// Factory
OnDeviceAi.install(context)                 // Android
OnDeviceAi.createEngine(descriptor)         // common
OnDeviceAi.createEngine(context, descriptor) // Android overload
OnDeviceAi.backendName()

// Engine
engine.model.load()
engine.model.unload()
engine.model.status   // StateFlow<ModelStatus>
engine.run(input)

// Helpers
MessageTriage(engine).classify(text)
FakeOnDeviceEngine()
ImagePreprocess.rgbBytesToNhwcFloat01(...)
result.toUiState()
```
