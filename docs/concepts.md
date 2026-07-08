# Concepts — what we ask of end developers

## One-sentence contract

> You provide a **model file** and **inputs** that match that model.  
> We provide **load / run / unload**, **typed I/O**, and **sealed results** so on-device ML fits your app architecture.

## What you bring

| You provide | Examples |
|-------------|----------|
| **Model artifact** | `.tflite` in `assets/`, downloaded file path; later `.mlmodelc` on iOS |
| **Descriptor** | `id`, `location`, `format` |
| **Inputs matching the model** | Text for a text classifier; float tensor for a custom net |
| **Product meaning** | Map `Negative` → “show fraud shortcuts” in *your* UI |
| **When to load/unload** | Load on feature entry; unload when leaving the screen if memory matters |

## What the library does

| Library provides | Examples |
|------------------|----------|
| Platform engine | Android TFLite; iOS shell → real backend later |
| Lifecycle | `load` / `unload`, `ModelStatus` flow |
| Inference call | `run(InferenceInput)` |
| Sealed outcomes | `InferenceResult.Success` / `Failure` + `InferenceError` |
| Optional domain helpers | `MessageTriage`, `FakeOnDeviceEngine`, `ImagePreprocess`, UI mappers |

## What you get back (important)

**Not always free-form text.**

| Model type | Input | Output |
|------------|--------|--------|
| Text classifier (demo) | `InferenceInput.Text` | `Classification` — **labels + scores** |
| Custom / vision | `InferenceInput.Tensor` or preprocessed image | `Tensor` / later task-specific |
| Embedding model (future) | Text or tensor | `Embedding` — float vector |

“Send text, get text” only if **you** format labels into a string for the UI.  
The library returns **structured** results so production apps can branch safely.

## Mental model vs chatbot

```text
This library:   text → { label: Negative, score: 0.91 }
Not this:       text → "Sure! I've locked your card and ..."
```

Generative LLMs are a different product surface (tokens, streaming, large weights). This kit is the **inference engine boundary** for on-device models you already have.

## Lifecycle diagram

```text
Unloaded ──load()──► Ready ──run()──► Success | Failure
              │                    │
              └── fail ──► Failed  │
                                   └── unload() ──► Unloaded
```

## Platform bootstrap

| Platform | Extra step |
|----------|------------|
| Android | `OnDeviceAi.install(context)` once (or `createEngine(context, descriptor)`) |
| iOS | Framework link; engine factory has no Application context |
| Unit tests | Use `FakeOnDeviceEngine` — no model file required |

## Common mistakes

1. **Wrong model for the input** — vision `.tflite` + `Text` → clear `NotSupported` / invalid input  
2. **Forgetting `load()`** → `ModelNotLoaded`  
3. **Expecting English paragraphs** from a sentiment model → you get labels  
4. **Calling TFLite from ViewModels** — depend on `OnDeviceInferenceEngine` / `MessageTriage` instead  
5. **Skipping sealed handling** — always `when` on Success/Failure for UI parity with network calls  

## Related

- [Engineer quickstart flow](flows/engineer-quickstart.md)
- [Public API](api/README.md)
