# Android backend (TFLite)

## Implementation

- Class: `AndroidTfliteEngine` (`ondevice-ai/src/androidMain/...`)
- Runtime:
  - `org.tensorflow:tensorflow-lite` — raw `Interpreter` (tensors)
  - `org.tensorflow.lite.task:text` — `NLClassifier` (text + model metadata)
- Entry: `OnDeviceAi.install(context)` then `OnDeviceAi.createEngine(descriptor)`  
  or `OnDeviceAi.createEngine(context, descriptor)`

## Model location

| `ModelDescriptor.location` | Behavior |
|----------------------------|----------|
| Absolute filesystem path | Opened directly |
| Relative path (e.g. `models/text_classification.tflite`) | Copied from `assets/` to cache, then opened |

## Threading

- Load/unload: `Dispatchers.IO`
- Run: `Dispatchers.Default`
- All interpreter / classifier access guarded by `Mutex`

## Supported inputs

| Input | Support |
|-------|---------|
| `InferenceInput.Text` | **Yes** — via `NLClassifier` when the `.tflite` has Task metadata (vocab + labels). Returns `InferenceOutput.Classification`. |
| `InferenceInput.Tensor` | Yes — float tensors, shape must match model input 0 |
| `InferenceInput.ImageBytes` | `NotSupported` (preprocess → tensor later) |

If text is requested but the model has no NLClassifier-compatible metadata, you get a clear `InferenceError.NotSupported`.

## Sample: text classification demo

Asset:

```
samples/android-app/src/main/assets/models/text_classification.tflite
```

Official TensorFlow **average word-vec** sentiment model (~752 KB): labels **Negative** / **Positive**.

UI flow (Northline triage):

1. Load model  
2. Enter support message (or tap a demo phrase)  
3. **Triage on device** → sealed `InferenceResult` with label scores  

See [design/scenario.md](../design/scenario.md) · [flows/support-triage.md](../flows/support-triage.md).

## Verify

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew :ondevice-ai:testDebugUnitTest
./gradlew :samples:android-app:assembleDebug
```
