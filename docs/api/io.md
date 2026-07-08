# API — Inputs & outputs

## `InferenceInput` (sealed)

| Type | Fields | Use when |
|------|--------|----------|
| `Text` | `text`, `maxTokens?` | Text classifiers / future NLP tasks |
| `Tensor` | `data: FloatArray`, `shape: IntArray`, `name?` | Raw model I/O |
| `ImageBytes` | `bytes`, `width`, `height`, `channels` | Pass-through; preprocess to tensor if engine needs floats |

## `InferenceOutput` (sealed)

| Type | Fields | Use when |
|------|--------|----------|
| `Classification` | `scores: List<LabelScore>` | Text/image classifiers |
| `Tensor` | `data`, `shape`, `name?` | Generic models |
| `Embedding` | `vector: FloatArray` | Similarity / local search |
| `Text` | `text: String` | Generative / decoded string tasks (if model provides) |

## `LabelScore`

```kotlin
data class LabelScore(
    val label: String,
    val score: Float,
    val index: Int = -1,
)
```

Example success payload for sentiment:

```kotlin
Classification(
  scores = [
    LabelScore("Negative", 0.91f, 0),
    LabelScore("Positive", 0.09f, 1),
  ]
)
```
