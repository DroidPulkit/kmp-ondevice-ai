# API — Results & errors

## `InferenceResult<T>` (sealed)

| Variant | |
|---------|--|
| `Success(value: T)` | Happy path |
| `Failure(error: InferenceError)` | Typed failure |

Helpers: `isSuccess`, `isFailure`, `getOrNull()`, `errorOrNull()`, `map`, `flatMap`, `onSuccess`, `onFailure`, `success()`, `failure()`.

**Always** handle both branches in UI/domain — same discipline as network `Result`.

## `InferenceError` (sealed)

| Type | When |
|------|------|
| `ModelNotLoaded` | `run` before successful `load` |
| `InvalidInput` | Blank text, wrong tensor size, etc. |
| `Backend(message, cause?)` | TFLite / native failure |
| `NotSupported(message, platform?)` | Input or platform path not implemented |
| `Cancelled` | Cooperative cancel (reserved) |

```kotlin
when (val r = engine.run(input)) {
    is InferenceResult.Success -> show(r.value)
    is InferenceResult.Failure -> showError(r.error.message)
}
```
