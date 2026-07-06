package ai.kmp.ondevice.inference

import ai.kmp.ondevice.model.ModelDescriptor
import ai.kmp.ondevice.model.ModelFormat
import ai.kmp.ondevice.model.ModelStatus
import ai.kmp.ondevice.result.InferenceError
import ai.kmp.ondevice.result.InferenceResult
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.task.core.BaseOptions
import org.tensorflow.lite.task.text.nlclassifier.NLClassifier
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * TFLite-backed [OnDeviceModel] + [OnDeviceInferenceEngine] for Android.
 *
 * - [InferenceInput.Tensor] → raw [Interpreter]
 * - [InferenceInput.Text] → [NLClassifier] (Task Library; tokenizes via model metadata)
 *
 * Thread-safety: all interpreter / classifier access is serialized with [mutex].
 */
class AndroidTfliteEngine(
    private val appContext: Context,
    override val descriptor: ModelDescriptor,
    private val numThreads: Int = 4,
) : OnDeviceModel,
    OnDeviceInferenceEngine {
    override val model: OnDeviceModel get() = this

    private val _status = MutableStateFlow<ModelStatus>(ModelStatus.Unloaded)
    override val status: StateFlow<ModelStatus> = _status.asStateFlow()

    private val mutex = Mutex()
    private var interpreter: Interpreter? = null
    private var nlClassifier: NLClassifier? = null
    private var resolvedModelFile: File? = null

    override suspend fun load(): InferenceResult<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (interpreter != null || nlClassifier != null) {
                    _status.value = ModelStatus.Ready
                    return@withContext InferenceResult.success(Unit)
                }
                if (descriptor.format != ModelFormat.Tflite && descriptor.format != ModelFormat.Generic) {
                    val err =
                        InferenceError.NotSupported(
                            message = "Android backend expects TFLite models; got ${descriptor.format}",
                            platform = "Android",
                        )
                    _status.value = ModelStatus.Failed(err.message)
                    return@withContext InferenceResult.failure(err)
                }
                _status.value = ModelStatus.Loading(progress = null)
                try {
                    val modelFile = resolveModelFile(descriptor.location)
                    resolvedModelFile = modelFile

                    val options =
                        Interpreter.Options().apply {
                            setNumThreads(numThreads)
                        }
                    interpreter = Interpreter(loadModelBuffer(modelFile), options)

                    // Text classification models with TFLite metadata (vocab + labels)
                    // work with NLClassifier out of the box.
                    nlClassifier =
                        runCatching {
                            val base = BaseOptions.builder().setNumThreads(numThreads).build()
                            val nlOptions =
                                NLClassifier.NLClassifierOptions
                                    .builder()
                                    .setBaseOptions(base)
                                    .build()
                            NLClassifier.createFromFileAndOptions(modelFile, nlOptions)
                        }.getOrNull()

                    _status.value = ModelStatus.Ready
                    InferenceResult.success(Unit)
                } catch (t: Throwable) {
                    cleanupLocked()
                    val err = InferenceError.Backend("Failed to load TFLite model: ${t.message}", t)
                    _status.value = ModelStatus.Failed(err.message, t)
                    InferenceResult.failure(err)
                }
            }
        }

    override suspend fun unload(): InferenceResult<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                try {
                    cleanupLocked()
                    _status.value = ModelStatus.Unloaded
                    InferenceResult.success(Unit)
                } catch (t: Throwable) {
                    InferenceResult.failure(InferenceError.Backend("Failed to unload model: ${t.message}", t))
                }
            }
        }

    override suspend fun run(input: InferenceInput): InferenceResult<InferenceOutput> =
        withContext(Dispatchers.Default) {
            mutex.withLock {
                try {
                    when (input) {
                        is InferenceInput.Tensor -> {
                            val interp =
                                interpreter
                                    ?: return@withLock InferenceResult.failure(InferenceError.ModelNotLoaded())
                            runTensorInternal(interp, input)
                        }
                        is InferenceInput.Text -> runTextInternal(input)
                        is InferenceInput.ImageBytes ->
                            InferenceResult.failure(
                                InferenceError.NotSupported(
                                    "ImageBytes preprocessing is not bundled yet. " +
                                        "Normalize pixels into InferenceInput.Tensor (e.g. NHWC float32).",
                                    platform = "Android/TFLite",
                                ),
                            )
                    }
                } catch (t: Throwable) {
                    InferenceResult.failure(
                        InferenceError.Backend("Inference failed: ${t.message}", t),
                    )
                }
            }
        }

    private fun runTextInternal(input: InferenceInput.Text): InferenceResult<InferenceOutput> {
        val classifier =
            nlClassifier
                ?: return InferenceResult.failure(
                    InferenceError.NotSupported(
                        message =
                            "This model does not support text classification via NLClassifier " +
                                "(missing Task metadata / vocab). Use InferenceInput.Tensor, or a " +
                                "Model Maker / Task Library text model such as text_classification.tflite.",
                        platform = "Android/TFLite",
                    ),
                )
        if (input.text.isBlank()) {
            return InferenceResult.failure(InferenceError.InvalidInput("Text input is blank"))
        }
        val categories = classifier.classify(input.text)
        val scores =
            categories
                .mapIndexed { index, category ->
                    LabelScore(
                        label = category.label,
                        score = category.score,
                        index = index,
                    )
                }.sortedByDescending { it.score }
        return InferenceResult.success(InferenceOutput.Classification(scores))
    }

    private fun runTensorInternal(
        interp: Interpreter,
        input: InferenceInput.Tensor,
    ): InferenceResult<InferenceOutput> {
        val inputTensor = interp.getInputTensor(0)
        val expectedShape = inputTensor.shape()
        val expectedElems = expectedShape.fold(1, Int::times)
        if (input.data.size != expectedElems) {
            return InferenceResult.failure(
                InferenceError.InvalidInput(
                    "Input size ${input.data.size} != model expected $expectedElems " +
                        "(shape=${expectedShape.contentToString()})",
                ),
            )
        }

        val outputTensor = interp.getOutputTensor(0)
        val outShape = outputTensor.shape()
        val outElems = outShape.fold(1, Int::times)
        val output = Array(1) { FloatArray(outElems) }

        val inputArray = reshapeForInterpreter(input.data, expectedShape)
        interp.run(inputArray, output)

        val flat = output[0]
        return InferenceResult.success(
            InferenceOutput.Tensor(data = flat, shape = outShape, name = outputTensor.name()),
        )
    }

    private fun reshapeForInterpreter(
        data: FloatArray,
        shape: IntArray,
    ): Any =
        when (shape.size) {
            1 -> data
            2 -> {
                val rows = shape[0]
                val cols = shape[1]
                Array(rows) { r ->
                    FloatArray(cols) { c -> data[r * cols + c] }
                }
            }
            3 -> {
                val d0 = shape[0]
                val d1 = shape[1]
                val d2 = shape[2]
                Array(d0) { a ->
                    Array(d1) { b ->
                        FloatArray(d2) { c -> data[a * d1 * d2 + b * d2 + c] }
                    }
                }
            }
            else -> {
                val buffer = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
                data.forEach { buffer.putFloat(it) }
                buffer.rewind()
                buffer
            }
        }

    private fun resolveModelFile(location: String): File {
        val direct = File(location)
        if (direct.isFile) return direct

        // Copy asset to cache so both Interpreter and NLClassifier can open a path.
        val out = File(appContext.cacheDir, "ondevice-ai-models/${location.replace('/', '_')}")
        if (!out.exists() || out.length() == 0L) {
            out.parentFile?.mkdirs()
            appContext.assets.open(location).use { input ->
                FileOutputStream(out).use { output -> input.copyTo(output) }
            }
        }
        return out
    }

    private fun loadModelBuffer(file: File): MappedByteBuffer {
        FileInputStream(file).use { fis ->
            val channel = fis.channel
            return channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size())
        }
    }

    private fun cleanupLocked() {
        runCatching { interpreter?.close() }
        interpreter = null
        runCatching { nlClassifier?.close() }
        nlClassifier = null
    }
}
