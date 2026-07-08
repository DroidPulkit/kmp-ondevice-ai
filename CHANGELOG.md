# Changelog

## 0.1.0 — unreleased

### Added

- Common API: `OnDeviceAi`, `OnDeviceInferenceEngine`, `OnDeviceModel`, `InferenceInput` / `Output`
- Sealed `InferenceResult` / `InferenceError` and `ModelStatus`
- Android: TFLite `Interpreter` (tensors) + Task Library `NLClassifier` (text)
- iOS: exploratory engine (compiles; `NotSupported` on run with roadmap)
- `MessageTriage` domain helper (Northline-style support classification)
- `FakeOnDeviceEngine` for unit tests
- `ImagePreprocess` RGB → NHWC float tensors
- `InferenceUiState` + mappers
- Android sample app with official `text_classification.tflite`
- Docs hub: `docs/` with getting started, concepts, public API, flows, guides, design, project
- Expanded unit tests (blank text, load failure, unknown labels, fake engine edges)
- ktlint, detekt (`config/detekt/detekt.yml`), Kover coverage, `qualityCheck` task
- GitHub Actions CI + optional `bitrise.yml`
- Gradle Maven publish (local) configuration
