# Flow — Unit testing with fakes

## Goal

Test ViewModels / repositories **without** emulators, TFLite, or model files.

## Pattern

```kotlin
// Production
class SupportTriageRepository(
    private val engine: OnDeviceInferenceEngine,
) {
    private val triage = MessageTriage(engine)
    suspend fun classify(text: String) = triage.classify(text)
}

// Test
@Test
fun negative_path() = runTest {
    val repo = SupportTriageRepository(FakeOnDeviceEngine())
    val r = repo.classify("Unauthorized charge")
    assertEquals(TriageLabel.Negative, r.getOrNull()?.label)
}
```

## Rules

1. Depend on **interfaces** (`OnDeviceInferenceEngine`), not Android types  
2. Use `FakeOnDeviceEngine` in `commonTest`  
3. Keep instrumentation tests only for “real model opens” smoke tests  

## Custom fake behavior

```kotlin
FakeOnDeviceEngine(
    onText = { InferenceResult.failure(InferenceError.Backend("boom")) },
)
```
