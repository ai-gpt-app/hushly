package com.app.hushly.storage.result

/** Returns the value of a success, and fails the test if this is anything else. */
internal fun <T> StorageResult<T>.successValue(): T =
    (this as? StorageResult.Success)?.value
        ?: throw AssertionError("Expected Success but was $this")