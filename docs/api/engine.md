# API — Engine & factory

## `OnDeviceAi` (expect/actual object)

Platform entry point.

| Member | Description |
|--------|-------------|
| `createEngine(descriptor): OnDeviceInferenceEngine` | Bind a model; does **not** load weights until `load()` |
| `backendName(): String` | e.g. `"Android/TFLite"` |
| `install(context)` **Android** | Store application context for asset paths |
| `createEngine(context, descriptor)` **Android** | Convenience that calls `install` |

## `OnDeviceInferenceEngine`

| Member | Description |
|--------|-------------|
| `model: OnDeviceModel` | Lifecycle handle |
| `suspend fun run(input: InferenceInput): InferenceResult<InferenceOutput>` | Single inference |
| `suspend fun runTensor(data, shape, inputName?)` | Default helper → `InferenceInput.Tensor` |

Implementations serialize access where the native runtime is not thread-safe (Android TFLite).

## `OnDeviceModel`

| Member | Description |
|--------|-------------|
| `descriptor: ModelDescriptor` | What was requested |
| `status: StateFlow<ModelStatus>` | Observe load state |
| `suspend fun load(): InferenceResult<Unit>` | Open runtime / weights |
| `suspend fun unload(): InferenceResult<Unit>` | Release resources |

## Typical sequence

```kotlin
val engine = OnDeviceAi.createEngine(descriptor)
engine.model.load()
val out = engine.run(InferenceInput.Text("..."))
engine.model.unload()
```
