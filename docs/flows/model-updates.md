# Flow — Downloaded / updated models

You are **not** limited to assets baked at install time.

## Pattern

1. Download `.tflite` with your existing networking stack (Ktor, WorkManager, etc.)  
2. Save to app-specific storage  
3. Point `ModelDescriptor.location` at the **absolute path**  
4. `unload()` old engine if any → `createEngine` → `load()`  

```kotlin
val path = File(context.filesDir, "models/triage_v2.tflite").absolutePath
val engine = OnDeviceAi.createEngine(
    context,
    ModelDescriptor(
        id = "triage_v2",
        location = path,
        format = ModelFormat.Tflite,
    ),
)
engine.model.load()
```

## Library scope (0.1)

| In scope | Out of scope (your app) |
|----------|-------------------------|
| Load from file path or assets | HTTP download, retries, checksums |
| Sealed load failures | Versioning UI, A/B models |
| Mutex-safe run | Background update scheduling |

A future `ModelManager` (download + progress in `ModelStatus.Loading`) is roadmap-only.
