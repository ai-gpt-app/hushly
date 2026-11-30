package com.app.hushly.storage.blob

import com.app.hushly.storage.result.StorageResult

/** Stores named blocks of bytes. It knows nothing about what they contain. */
internal interface BlobStorage {

    /** Returns the bytes stored under [name], NotFound if there are none, or Failure. */
    fun read(name: String): StorageResult<ByteArray>

    /** Replaces whatever is stored under [name] with [bytes]. A failure keeps the old bytes. */
    fun write(name: String, bytes: ByteArray): StorageResult<Unit>

    /** Removes [name]. Succeeds if nothing was stored under it. */
    fun delete(name: String): StorageResult<Unit>
}