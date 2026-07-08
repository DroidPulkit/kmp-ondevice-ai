# Documentation — kmp-ondevice-ai

**Audience map**

| You are… | Start here |
|----------|------------|
| App engineer integrating the library | [Getting started](getting-started.md) → [What we ask of you](concepts.md) → [Flows](flows/README.md) |
| Looking up types and methods | [Public API](api/README.md) |
| Wiring Android / iOS | [Guides](guides/README.md) |
| Wanting the “why” / architecture story | [Design](design/README.md) |
| Maintainer / project status | [Project](project/README.md) |

---

## Quick mental model

```text
1. Put a model file in the app (e.g. assets/models/*.tflite)
2. OnDeviceAi.createEngine(ModelDescriptor(...))
3. load()
4. run(Text | Tensor | …)  →  InferenceResult.Success | Failure
5. Map result into your UI / repository layer
```

This is **not** “chatbot in a box.”  
It is a **multiplatform inference boundary**: lifecycle, inputs/outputs, sealed errors — same shape as a production data source.

---

## Sections

### [Getting started](getting-started.md)
Install, first load, first classification.

### [Concepts](concepts.md)
What end developers must provide vs what the library does.

### [Public API](api/README.md)
Stable surface: engine, results, triage, fakes, preprocess, UI helpers.

### [Flows](flows/README.md)
End-to-end usage patterns (engineer quickstart, clean architecture, support triage, vision tensors, testing).

### [Guides](guides/README.md)
Platform backends (Android TFLite, iOS options).

### [Design](design/README.md)
Scenario (Northline), architecture diagrams, product rationale.

### [Project](project/README.md)
Project status — not required for library users.

---

## Sample in this repo

`samples/android-app` — Compose UI + official word-vec **text classification** `.tflite` (Negative / Positive), using `MessageTriage`.
