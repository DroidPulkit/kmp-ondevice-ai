# Contributing

Thanks for interest in `kmp-ondevice-ai`.

## Dev setup

- JDK **17**
- Android SDK (compileSdk 35)
- Xcode (for iOS framework tasks)
- Prefer a machine with comfortable RAM for Kotlin/Native iOS framework links

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew :ondevice-ai:testDebugUnitTest
./gradlew :samples:android-app:assembleDebug
```

## Guidelines

1. **Engine boundary first** — keep platform ML details behind `OnDeviceInferenceEngine`.
2. **Sealed errors** — prefer `InferenceResult.Failure` over throwing across API boundaries.
3. **Tests** — common logic must have `commonTest` coverage; use `FakeOnDeviceEngine`.
4. **Docs** — update `docs/` and `CHANGELOG.md` for user-visible changes.
5. **License** — Apache 2.0; only contribute code you can license under Apache 2.0.

## Project layout

| Path | Role |
|------|------|
| `ondevice-ai/` | Library |
| `samples/android-app/` | Demo (text triage) |
| `docs/` | Public docs hub — see `docs/README.md` |
| `docs/api/` | Public API reference |
| `docs/flows/` | End-developer usage flows |
| `docs/project/` | Project status (maintainers) |

## Pull requests

- Small, focused PRs  
- Green `./gradlew build` when possible (iOS link may be skipped in CI on some runners)  
- Describe Android vs iOS impact clearly  
