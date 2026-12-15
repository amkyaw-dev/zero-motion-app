package com.motion.core.common

/**
 * Functional result type used across the app for operations that can fail with
 * a user-presentable message.
 */
sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Failure(val error: Error) : Result<Nothing>

    data class Error(
        val code: ErrorCode,
        val message: String,
        val cause: Throwable? = null,
    )

    enum class ErrorCode {
        IO,
        PARSE,
        VALIDATION,
        UNSUPPORTED_FORMAT,
        FILE_TOO_LARGE,
        CANCELLED,
        EXPORT,
        UNKNOWN,
    }
}

inline fun <T> Result<T>.onSuccess(block: (T) -> Unit): Result<T> {
    if (this is Result.Success) block(value)
    return this
}

inline fun <T> Result<T>.onFailure(block: (Result.Error) -> Unit): Result<T> {
    if (this is Result.Failure) block(error)
    return this
}

inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(value))
    is Result.Failure -> this
}

inline fun <T, R> Result<T>.flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
    is Result.Success -> transform(value)
    is Result.Failure -> this
}

fun <T> Result<T>.getOrNull(): T? = (this as? Result.Success)?.value

fun <T> Result<T>.getOrElse(default: () -> T): T = (this as? Result.Success)?.value ?: default()

fun <T> success(value: T): Result<T> = Result.Success(value)
fun <T> failure(code: Result.ErrorCode, message: String, cause: Throwable? = null): Result<T> =
    Result.Failure(Result.Error(code, message, cause))