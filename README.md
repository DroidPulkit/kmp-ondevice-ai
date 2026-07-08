# kmp-ondevice-ai

**Unified on-device AI inference for Kotlin Multiplatform.**

One Kotlin API to **load → run → unload** on-device models, with **sealed results** that fit production clean architecture. Android TFLite is implemented; iOS is exploratory with a documented path (including TFLite-on-iOS).

| | |
|--|--|
| **Version** | 0.1.0 · Apache 2.0 |
| **Docs** | **[docs/](docs/README.md)** ← start here |
| **Sample** | `samples/android-app` (text classification triage) |

---

## Documentation map

Everything detailed lives under **`docs/`**. This README is the front door only.

| Doc | For |
|-----|-----|
| [docs/README.md](docs/README.md) | **Docs home** |
| [Getting started](docs/getting-started.md) | First integration in minutes |
| [Concepts](docs/concepts.md) | What we ask of you vs what the library does |
| [Public API](docs/api/README.md) | Types and methods |
| [Flows](docs/flows/README.md) | Engineer quickstart, triage, vision, testing, model updates |
| [Guides](docs/guides/README.md) | Android / iOS backends |
| [Design](docs/design/README.md) | Northline scenario + architecture |
| [Project status](docs/project/STATUS.md) | Done / remaining (maintainers) |

---

## What we ask end developers to do

```text
1. Put a model file in the app          (e.g. assets/models/*.tflite)
2. createEngine(ModelDescriptor)
3. load()
4. run(Text) or MessageTriage.classify(text)
5. when (Success / Failure) → update UI
```

**Return value:** structured results (labels + scores, tensors, …) — not a free-form chatbot reply unless your model produces text.

Full explanation: [docs/concepts.md](docs/concepts.md) · [docs/flows/engineer-quickstart.md](docs/flows/engineer-quickstart.md)

---

## Minimal example (Android)

```kotlin
OnDeviceAi.install(this) // Application.onCreate

val triage = MessageTriage(
    OnDeviceAi.createEngine(
        ModelDescriptor(
            id = "triage",
            location = "models/text_classification.tflite",
            format = ModelFormat.Tflite,
        ),
    ),
)

when (val r = triage.classify("Unauthorized charge, lock my card.")) {
    is InferenceResult.Success -> println("${r.value.label} ${r.value.confidence}")
    is InferenceResult.Failure -> println(r.error.message)
}
```

---

## Build & quality

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew qualityCheck          # unit tests + ktlint + detekt + coverage report
./gradlew :samples:android-app:assembleDebug
./gradlew :ondevice-ai:publishToMavenLocal
```

CI: [`.github/workflows/ci.yml`](.github/workflows/ci.yml) · optional Bitrise: [`bitrise.yml`](bitrise.yml)

See [CONTRIBUTING.md](CONTRIBUTING.md) · [CHANGELOG.md](CHANGELOG.md)

---

## License

Apache 2.0 — [LICENSE](LICENSE)
