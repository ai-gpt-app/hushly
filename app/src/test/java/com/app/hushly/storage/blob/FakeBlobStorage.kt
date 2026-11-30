package com.app.hushly.storage.blob

import com.app.hushly.storage.result.StorageResult

/**
 * In-memory blob storage for tests. While [isFailing] is true every operation fails. While
 * [isWriteFailing] is true only writes fail.
 */
internal class FakeBlobStorage : BlobStorage {

    val files: MutableMap<String, ByteArray> = mutableMapOf()
    var isFailing: Boolean = false
    var isWriteFailing: Boolean = false

    override fun read(name: String): StorageResult<ByteArray> {
        if (isFailing) return StorageResult.Failure
        val stored = files[name] ?: return StorageResult.NotFound
        return StorageResult.Success(stored.copyOf())
    }

    override fun write(name: String, bytes: ByteArray): StorageResult<Unit> {
        if (isFailing || isWriteFailing) return StorageResult.Failure
        files[name] = bytes.copyOf()
        return StorageResult.Success(Unit)
    }

    override fun delete(name: String): StorageResult<Unit> {
        if (isFailing) return StorageResult.Failure
        files.remove(name)
        return StorageResult.Success(Unit)
    }
}