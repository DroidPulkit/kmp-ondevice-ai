# iOS backend exploration

Status: **design + compiling shell** (`IosExploratoryEngine`). No real inference yet.

## Options compared

| Option | Pros | Cons | Fit for this lib |
|--------|------|------|------------------|
| **Core ML** | Neural Engine, App Store–friendly, mature `MLModel` / Vision | Model conversion pipeline (coremltools), Swift/ObjC interop from K/N | **Recommended production path** |
| **MLX Swift** | Great for on-device LLM / research, Apple Silicon | Newer, SKIE/Swift package bridge complexity, weaker older devices | Strong for LLM demos on M-series |
| **TFLite C API** | Parity with Android TFLite models | Binary size, fewer Apple-specific opts | Good for “same .tflite everywhere” |

## Recommended phased approach

### Phase 1 — Shell (done)

- `expect object OnDeviceAi` → `IosExploratoryEngine`
- `load()` succeeds (status Ready) so shared UI can exercise lifecycle
- `run()` → `InferenceError.NotSupported` with format-specific next step

### Phase 2 — Core ML actual

1. Convert a small classifier to `.mlmodelc` with coremltools.
2. Thin **Swift** wrapper:

   ```swift
   // Pseudo
   final class CoreMlRunner {
     let model: MLModel
     func predict(multiArray: MLMultiArray) throws -> MLMultiArray
   }
   ```

3. Expose to Kotlin via:
   - **cinterop** to an ObjC header, or
   - **SKIE**-friendly shared module calling Swift (if runner lives in the app), or
   - Implement prediction in `iosMain` using platform libraries if bindings exist.

4. Map `MLMultiArray` ↔ `InferenceInput.Tensor` / `InferenceOutput.Tensor`.

### Phase 3 — MLX Swift (optional LLM track)

- Keep MLX **out** of the core library binary if possible.
- Provide a documented **adapter interface** in the sample iOS app that implements the same `OnDeviceInferenceEngine` contract in Swift, or a second KMP module `ondevice-ai-mlx`.
- Useful for on-device LLM demos without blocking the Android TFLite MVP.

### Phase 4 — Optional TFLite iOS

Only if product requires identical `.tflite` artifacts; otherwise prefer Core ML conversion for Apple devices.

## Build targets

| Host | Typical targets |
|------|-----------------|
| Intel Mac | `iosX64` (simulator), `iosArm64` (device) |
| Apple Silicon | `iosSimulatorArm64`, `iosArm64` |

Kotlin/Native iOS linking is heavier than Android; prefer a machine with comfortable RAM for full framework builds.

## Current MVP scope

- **Ship:** Android TFLite + common sealed API + iOS shell + this doc  
- **Next:** Core ML backend; optional MLX module later  
