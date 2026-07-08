# API — Testing

## `FakeOnDeviceEngine`

In-memory engine — **no** TFLite, **no** model file.

- Default text heuristic: phrases with “crash” / “unauthorized” / “fraud” → Negative  
- Implements `OnDeviceInferenceEngine` + `OnDeviceModel`  
- Exposes `loadCount` / `runCount` for assertions  

```kotlin
val fake = FakeOnDeviceEngine()
val triage = MessageTriage(fake)
val result = triage.classify("Unauthorized charge")
assertEquals(TriageLabel.Negative, result.getOrNull()?.label)
```

Inject `OnDeviceInferenceEngine` in production code so tests swap fakes easily.
