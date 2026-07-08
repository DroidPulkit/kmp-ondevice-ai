# Getting started

## Requirements

- JDK 17+
- Android app: minSdk 24+, TFLite pulled in transitively via this library
- iOS: framework build (inference backend still exploratory — see [guides/ios-backend.md](guides/ios-backend.md))

## Add the dependency

Until Maven Central:

```kotlin
// settings: include the module, or publishToMavenLocal first
implementation(project(":ondevice-ai"))
// or after ./gradlew :ondevice-ai:publishToMavenLocal
// implementation("ai.kmp.ondevice:ondevice-ai:0.1.0")
```

## 5-minute path (Android text classification)

### 1. Place a model

```text
app/src/main/assets/models/text_classification.tflite
```

Use a TFLite model with **text classification metadata** (vocab + labels), e.g. the official Task Library word-vec model.  
Re-download for the sample: `./scripts/download_text_model.sh`

### 2. Install context once

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        OnDeviceAi.install(this)
    }
}
```

### 3. Create engine + triage helper

```kotlin
val engine = OnDeviceAi.createEngine(
    ModelDescriptor(
        id = "support_triage",
        location = "models/text_classification.tflite",
        format = ModelFormat.Tflite,
    ),
)
val triage = MessageTriage(engine)
```

### 4. Classify

```kotlin
when (val result = triage.classify("Unauthorized charge, lock my card.")) {
    is InferenceResult.Success -> {
        println(result.value.label)      // Negative / Positive / Unknown
        println(result.value.confidence)
    }
    is InferenceResult.Failure -> println(result.error.message)
}
```

### 5. Wire UI (optional helpers)

```kotlin
_ui.value = result.toUiState()           // InferenceUiState
// or
text = result.toTriageUiMessage()
```

## Next reading

- [Concepts — what we ask of you](concepts.md)
- [Flows — other usage patterns](flows/README.md)
- [Public API reference](api/README.md)
- [Android guide](guides/android.md)
