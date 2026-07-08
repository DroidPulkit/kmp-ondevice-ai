# Flow — Vision / raw tensors

When the model is **not** a Task Library text classifier.

## Path A — You already have floats

```kotlin
engine.model.load()
engine.run(
    InferenceInput.Tensor(
        data = features,
        shape = intArrayOf(1, featureCount),
    ),
)
// → InferenceOutput.Tensor (or Classification if you post-process)
```

Shape must match the model’s input tensor (Android validates size).

## Path B — RGB bytes → tensor → run

```kotlin
val tensor = ImagePreprocess.rgbBytesToNhwcFloatMinusOneOne(
    bytes = rgb,
    width = w,
    height = h,
)
engine.run(tensor)
```

## Path C — `ImageBytes` input

Today many backends may return `NotSupported` and ask you to preprocess (Path B).  
That keeps the core engine honest about what each platform implements.

## Checklist

- [ ] Confirm model input dtype/layout (NHWC vs NCHW)  
- [ ] Normalize the way the model was trained (`[0,1]` vs `[-1,1]`)  
- [ ] Don’t use `MessageTriage` (text-only helper)  
