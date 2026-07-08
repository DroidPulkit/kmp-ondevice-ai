# API — Model descriptor & status

## `ModelDescriptor`

```kotlin
data class ModelDescriptor(
    val id: String,
    val displayName: String = id,
    val location: String,              // asset path or absolute file path
    val format: ModelFormat = ModelFormat.Tflite,
    val metadata: Map<String, String> = emptyMap(),
)
```

| Field | Notes |
|-------|--------|
| `location` | Android: `models/foo.tflite` → `assets/`; or `/data/.../foo.tflite` |
| `format` | Hints backend selection (`Tflite`, `CoreMl`, `Mlx`, `Generic`) |
| `metadata` | Free-form; for your app/docs, not required by engine |

## `ModelFormat`

`Tflite` · `CoreMl` · `Mlx` · `Generic`

## `ModelStatus` (sealed)

| Variant | Meaning |
|---------|---------|
| `Unloaded` | Not loaded |
| `Loading(progress?)` | In progress (`progress` optional 0–1) |
| `Ready` | Safe to `run` |
| `Failed(message, cause?)` | Load failed; inspect message |
