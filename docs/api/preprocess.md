# API — Image preprocess

## `ImagePreprocess`

Pure Kotlin helpers. **Does not** decode JPEG/PNG — pass raw RGB/RGBA bytes.

| Function | Output |
|----------|--------|
| `rgbBytesToNhwcFloat01(bytes, w, h, channels=3)` | Tensor shape `[1,h,w,3]`, values in \[0,1\] |
| `rgbBytesToNhwcFloatMinusOneOne(...)` | Same layout, values in \[-1,1\] (MobileNet-style) |
| `imageBytesToTensor(ImageBytes, NormalizeRange)` | Convenience |

Then:

```kotlin
engine.run(ImagePreprocess.imageBytesToTensor(imageBytes))
```

Engines that only accept tensors will use this path; full `ImageBytes` support in backends may still return `NotSupported` and expect you to preprocess first.
