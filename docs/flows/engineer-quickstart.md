# Flow — Engineer quickstart

**Question this answers:** *“What do I actually have to do as an app developer?”*

## Short answer

1. Save a `.tflite` where the app can read it  
2. Point the library at it with `ModelDescriptor`  
3. `load()`  
4. Send **text** (or tensors)  
5. Get back a **structured** `InferenceResult` (labels/scores or tensors) — map to UI yourself  

## Step by step

### 1. Model file

```text
app/src/main/assets/models/my_model.tflite
```

Or later: download to app storage and use an absolute path.

### 2. One-time Android setup

```kotlin
OnDeviceAi.install(applicationContext)
```

### 3. Create + load

```kotlin
val engine = OnDeviceAi.createEngine(
    ModelDescriptor(
        id = "my_model",
        location = "models/my_model.tflite",
        format = ModelFormat.Tflite,
    ),
)
engine.model.load()  // check InferenceResult
```

### 4a. Text classification model

```kotlin
val result = engine.run(InferenceInput.Text("User typed this"))
// or
val result = MessageTriage(engine).classify("User typed this")
```

**Return:** `Classification` / `TriageResult` — **not** a chatbot reply.

### 4b. Custom float model

```kotlin
engine.run(
    InferenceInput.Tensor(
        data = floatArrayOf(/* ... */),
        shape = intArrayOf(1, /* features */),
    ),
)
```

### 5. Handle sealed result

```kotlin
when (result) {
    is InferenceResult.Success -> /* update UI */
    is InferenceResult.Failure -> /* show result.error.message */
}
```

### 6. Unload when done (optional but good)

```kotlin
engine.model.unload()
```

## Checklist

- [ ] Model matches the input type you’ll send  
- [ ] `install` called on Android  
- [ ] `load` succeeded before `run`  
- [ ] UI handles Failure  
- [ ] Tests use `FakeOnDeviceEngine` for domain logic  

## See also

- [Concepts](../concepts.md)  
- [Support triage flow](support-triage.md)  
- [Sample app](../../samples/android-app/)  
