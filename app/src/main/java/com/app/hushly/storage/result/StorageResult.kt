package com.app.hushly.storage.result

/** Outcome of a storage operation. Failures carry no details, so nothing sensitive can leak. */
internal sealed interface StorageResult<out T> {

    /** The operation worked and produced [value]. */
    data class Success<out T>(val value: T) : StorageResult<T>

    /** Nothing is stored under that name. Only reads return this. */
    data object NotFound : StorageResult<Nothing>

    /** The operation failed. The cause has already been logged as a type name. */
    data object Failure : StorageResult<Nothing>
}

/** Runs [next] with the value if this is a success. NotFound and Failure pass through unchanged. */
internal inline fun <T, R> StorageResult<T>.andThen(
    next: (T) -> StorageResult<R>,
): StorageResult<R> = when (this) {
    is StorageResult.Success -> next(value)
    StorageResult.NotFound -> StorageResult.NotFound
    StorageResult.Failure -> StorageResult.Failure
}