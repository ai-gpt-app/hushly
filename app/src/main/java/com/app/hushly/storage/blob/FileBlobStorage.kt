package com.app.hushly.storage.blob

import com.app.hushly.logger.Logger
import com.app.hushly.storage.result.StorageResult
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Keeps each blob in a file inside [directory]. A write goes to a temporary file first and
 * is then moved over the old file in one step, so a crash never leaves a half-written file.
 *
 * Every function throws [IllegalArgumentException] if [name] is not a plain file name.
 */
internal class FileBlobStorage(
    private val directory: File,
    private val logger: Logger,
) : BlobStorage {

    override fun read(name: String): StorageResult<ByteArray> {
        val file = fileFor(name)
        if (!file.isFile) return StorageResult.NotFound
        return attempt { file.readBytes() }
    }

    override fun write(name: String, bytes: ByteArray): StorageResult<Unit> {
        val target = fileFor(name)
        return attempt { writeThenMove(target, bytes) }
    }

    override fun delete(name: String): StorageResult<Unit> {
        val file = fileFor(name)
        return attempt { Files.deleteIfExists(file.toPath()) }.andDiscard()
    }

    private fun writeThenMove(target: File, bytes: ByteArray) {
        directory.mkdirs()
        val temp = File(directory, target.name + TEMP_SUFFIX)
        temp.writeBytes(bytes)
        Files.move(
            temp.toPath(),
            target.toPath(),
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING,
        )
    }

    private fun fileFor(name: String): File {
        require(isPlainFileName(name)) { "Not a plain file name" }
        return File(directory, name)
    }

    private fun isPlainFileName(name: String): Boolean =
        name.isNotEmpty() && name != "." && name != ".." && name.none { it in SEPARATORS }

    private fun <T> attempt(action: () -> T): StorageResult<T> = try {
        StorageResult.Success(action())
    } catch (error: IOException) {
        logger.error(TAG, error)
        StorageResult.Failure
    }

    private fun StorageResult<Boolean>.andDiscard(): StorageResult<Unit> = when (this) {
        is StorageResult.Success -> StorageResult.Success(Unit)
        StorageResult.NotFound -> StorageResult.NotFound
        StorageResult.Failure -> StorageResult.Failure
    }

    private companion object {
        const val TAG = "FileBlobStorage"
        const val TEMP_SUFFIX = ".tmp"

        /** Characters that would let a name escape the storage directory. */
        const val SEPARATORS = "/\\"
    }
}