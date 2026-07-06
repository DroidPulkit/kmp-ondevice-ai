package ai.kmp.ondevice.inference

import ai.kmp.ondevice.model.ModelDescriptor
import android.content.Context
import java.lang.ref.WeakReference

/**
 * Android entry: call [OnDeviceAi.install] once from Application.onCreate
 * (or pass Context via createEngine overload).
 */
actual object OnDeviceAi {
    private var contextRef: WeakReference<Context>? = null

    fun install(context: Context) {
        contextRef = WeakReference(context.applicationContext)
    }

    actual fun createEngine(descriptor: ModelDescriptor): OnDeviceInferenceEngine {
        val ctx =
            contextRef?.get()
                ?: error(
                    "OnDeviceAi.install(context) must be called before createEngine() on Android. " +
                        "Use Application context in Application.onCreate().",
                )
        return AndroidTfliteEngine(ctx, descriptor)
    }

    /**
     * Explicit Context variant (preferred in samples / DI).
     */
    fun createEngine(
        context: Context,
        descriptor: ModelDescriptor,
    ): OnDeviceInferenceEngine {
        install(context)
        return AndroidTfliteEngine(context.applicationContext, descriptor)
    }

    actual fun backendName(): String = "Android/TFLite"
}
