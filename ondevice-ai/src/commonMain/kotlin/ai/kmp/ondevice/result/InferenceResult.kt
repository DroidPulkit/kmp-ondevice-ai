package ai.kmp.ondevice.result

/**
 * Sealed result type for on-device inference — mirrors production clean-arch
 * `Result<Entity>` patterns so ViewModels can map straight into UiState.
 */
sealed class InferenceResult<out T> {
    data class Success<T>(
        val value: T,
    ) : InferenceResult<T>()

    data class Failure(
        val error: InferenceError,
    ) : InferenceResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isFailure: Boolean get() = this is Failure

    fun getOrNull(): T? = (this as? Success)?.value

    fun errorOrNull(): InferenceError? = (this as? Failure)?.error

    inline fun <R> map(transform: (T) -> R): InferenceResult<R> =
        when (this) {
            is Success -> Success(transform(value))
            is Failure -> this
        }

    inline fun <R> flatMap(transform: (T) -> InferenceResult<R>): InferenceResult<R> =
        when (this) {
            is Success -> transform(value)
            is Failure -> this
        }

    inline fun onSuccess(block: (T) -> Unit): InferenceResult<T> {
        if (this is Success) block(value)
        return this
    }

    inline fun onFailure(block: (InferenceError) -> Unit): InferenceResult<T> {
        if (this is Failure) block(error)
        return this
    }

    companion object {
        fun <T> success(value: T): InferenceResult<T> = Success(value)

        fun failure(error: InferenceError): InferenceResult<Nothing> = Failure(error)

        fun failure(
            message: String,
            cause: Throwable? = null,
        ): InferenceResult<Nothing> = Failure(InferenceError.Backend(message, cause))
    }
}

sealed class InferenceError {
    abstract val message: String

    data class ModelNotLoaded(
        override val message: String = "Model is not loaded",
    ) : InferenceError()

    data class InvalidInput(
        override val message: String,
    ) : InferenceError()

    data class Backend(
        override val message: String,
        val cause: Throwable? = null,
    ) : InferenceError()

    data class NotSupported(
        override val message: String,
        val platform: String? = null,
    ) : InferenceError()

    data class Cancelled(
        override val message: String = "Inference cancelled",
    ) : InferenceError()
}
