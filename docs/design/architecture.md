# Architecture — kmp-ondevice-ai

Source of truth for the unified on-device inference API (Path B: Android first, iOS exploratory).

**Why we built this (product story):** [scenario.md](scenario.md) — Northline on-device support triage.

## Goals

- One Kotlin API for load → run → unload across platforms.
- Sealed `InferenceResult` / `InferenceError` that plug into production clean-arch ViewModels.
- Android ships a real **TFLite** backend.
- iOS compiles with a structured exploratory backend; Core ML / MLX documented next.

## Library layering

```mermaid
flowchart TD
    subgraph Common["commonMain"]
        API["OnDeviceAi / OnDeviceInferenceEngine"]
        Model["OnDeviceModel + ModelStatus"]
        IO["InferenceInput / InferenceOutput"]
        Result["InferenceResult / InferenceError"]
    end

    subgraph Android["androidMain"]
        TF["AndroidTfliteEngine\n(Interpreter + Mutex)"]
        Assets["File path or assets/*.tflite"]
    end

    subgraph iOS["iosMain"]
        Exploratory["IosExploratoryEngine\n(NotSupported until wired)"]
        Future["Core ML · MLX Swift · TFLite C"]
    end

    App["KMP app / sample"] --> API
    API --> Result
    API --> Model
    API --> IO
    API --> TF
    API --> Exploratory
    TF --> Assets
    Exploratory -.-> Future
```

## Integration with production clean arch

```mermaid
flowchart TD
    VM["ViewModel\nStateFlow UiState"]
    Repo["Repository interface"]
    Impl["InferenceRepositoryImpl"]
    Engine["OnDeviceInferenceEngine"]

    VM -->|"suspend call"| Repo
    Repo --> Impl
    Impl --> Engine
    Engine -->|"InferenceResult T"| Impl
    Impl -->|"map to Entity / UiState"| VM
```

Typical mapping:

```kotlin
when (val r = engine.run(input)) {
    is InferenceResult.Success -> UiState.Content(r.value)
    is InferenceResult.Failure -> UiState.Error(r.error.message)
}
```

## Android backend (shipped)

| Concern | Approach |
|--------|----------|
| Runtime | TensorFlow Lite `Interpreter` |
| Model source | Absolute file path **or** `assets/` path |
| Concurrency | `Mutex` serializes interpreter use |
| Threads | `Dispatchers.IO` load / `Default` run |
| Text / image | Explicit `NotSupported` until tokenizer / preprocess helpers land |

## iOS backend (explored)

See [guides/ios-backend.md](../guides/ios-backend.md) for trade-offs (Core ML vs MLX vs TFLite C).

Current code: `IosExploratoryEngine` loads metadata only and returns `InferenceError.NotSupported` on `run()` with actionable messages.

## Module layout

```
ondevice-ai/
  src/commonMain/   # API + sealed types
  src/commonTest/   # pure Kotlin tests
  src/androidMain/  # TFLite
  src/iosMain/      # exploratory shell
samples/android-app/
docs/               # public docs hub — see docs/README.md
```
