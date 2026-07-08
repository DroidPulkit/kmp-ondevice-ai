# Flow — Clean architecture integration

How to use `kmp-ondevice-ai` the way a production KMP team would (Northline support triage).

Also see: [engineer quickstart](engineer-quickstart.md) · [support triage](support-triage.md) · [API](../api/README.md)

## Layers

```text
Compose / SwiftUI
    → ViewModel (StateFlow<InferenceUiState>)
        → MessageTriage / SupportTriageRepository
            → OnDeviceInferenceEngine
                Android: AndroidTfliteEngine
                iOS:     IosExploratoryEngine → Core ML
                Tests:   FakeOnDeviceEngine
```

## 1. Application bootstrap (Android)

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        OnDeviceAi.install(this)
    }
}
```

## 2. Create engine once (Koin / manual DI)

```kotlin
val engine: OnDeviceInferenceEngine = OnDeviceAi.createEngine(
    ModelDescriptor(
        id = "support_triage",
        displayName = "Support message classifier",
        location = "models/text_classification.tflite",
        format = ModelFormat.Tflite,
    ),
)

val triage = MessageTriage(engine)
```

## 3. Repository (shared `commonMain`)

```kotlin
class SupportTriageRepository(
    private val triage: MessageTriage,
) {
    suspend fun classifyMessage(text: String): InferenceResult<TriageResult> =
        triage.classify(text)
}
```

## 4. ViewModel

```kotlin
class TriageViewModel(
    private val repo: SupportTriageRepository,
) : ViewModel() {
    private val _ui = MutableStateFlow<InferenceUiState<TriageResult>>(InferenceUiState.Idle)
    val ui: StateFlow<InferenceUiState<TriageResult>> = _ui.asStateFlow()

    fun onSubmit(text: String) {
        viewModelScope.launch {
            _ui.value = InferenceUiState.Loading
            _ui.value = repo.classifyMessage(text).toUiState()
        }
    }
}
```

## 5. Unit tests (no device / no TFLite)

```kotlin
@Test
fun repository_maps_negative() = runTest {
    val fake = FakeOnDeviceEngine()
    val repo = SupportTriageRepository(MessageTriage(fake))
    val result = repo.classifyMessage("Unauthorized charge")
    assertEquals(TriageLabel.Negative, result.getOrNull()?.label)
}
```

## 6. UI mapping

```kotlin
when (val state = ui.collectAsState().value) {
    is InferenceUiState.Loading -> CircularProgressIndicator()
    is InferenceUiState.Ready -> Text("Triage: ${state.value.label} ${state.value.confidence}")
    is InferenceUiState.Error -> Text(state.message)
    InferenceUiState.Idle -> { }
}
```

## 7. Image models (optional)

```kotlin
val tensor = ImagePreprocess.imageBytesToTensor(
    InferenceInput.ImageBytes(rgbBytes, width, height),
    NormalizeRange.MinusOneToOne,
)
engine.run(tensor)
```

## Do / don’t

| Do | Don’t |
|----|--------|
| Depend on `OnDeviceInferenceEngine` in domain layer | Call TFLite APIs from ViewModels |
| Use `FakeOnDeviceEngine` in unit tests | Require emulator for every repository test |
| Map `InferenceResult` → `InferenceUiState` | Throw raw exceptions across layers |
| Keep model files in assets / documented paths | Hard-code absolute machine paths |
