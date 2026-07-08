# iOS sample notes

There is **no full iOS sample app** in-repo yet. The library **does** produce an `OnDeviceAI` framework for:

- `iosX64` (Intel simulator)
- `iosArm64` (device)
- `iosSimulatorArm64` (Apple Silicon simulator)

## Build framework

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
# Intel Mac simulator:
./gradlew :ondevice-ai:linkDebugFrameworkIosX64
# Apple Silicon simulator:
./gradlew :ondevice-ai:linkDebugFrameworkIosSimulatorArm64
```

Outputs under `ondevice-ai/build/bin/`.

## Current runtime behavior

`IosExploratoryEngine`:

- `load()` → Ready (API lifecycle works)
- `run()` → `InferenceError.NotSupported` with Core ML / MLX next-step message

## Recommended sample (next)

1. Create Xcode iOS app  
2. Embed `OnDeviceAI.framework`  
3. Call shared `MessageTriage` from Kotlin via the framework **or** keep triage in shared module consumed by the app  
4. Wire Core ML model (`.mlmodelc`) behind a new `IosCoreMlEngine` implementing the same interfaces  

See [ios-backend.md](ios-backend.md) for backend choice (Core ML recommended for production).
