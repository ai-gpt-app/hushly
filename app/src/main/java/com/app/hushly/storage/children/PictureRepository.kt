package com.app.hushly.storage.children

import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException

/** The small pictures kept from each child's scan, one encrypted file per child. */
internal class PictureRepository(
    private val directory: File,
    private val blobs: BlobStorage,
    private val cipher: BlobCipher,
) {

    /** Replaces the pictures of the child called [name]. */
    fun save(name: String, pictures: List<ByteArray>): StorageResult<Unit> {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(pictures.size)
            pictures.forEach {
                output.writeInt(it.size)
                output.write(it)
            }
        }
        val sealed = cipher.encrypt(buffer.toByteArray()) as? StorageResult.Success
            ?: return StorageResult.Failure
        return blobs.write(fileName(name), sealed.value)
    }

    /** Returns the pictures, or an empty list if there are none or they cannot be read. */
    fun load(name: String): List<ByteArray> {
        val sealed = blobs.read(fileName(name)) as? StorageResult.Success ?: return emptyList()
        val plain = cipher.decrypt(sealed.value) as? StorageResult.Success ?: return emptyList()
        return parse(plain.value)
    }

    /** Removes the pictures of the child called [name]. */
    fun delete(name: String): StorageResult<Unit> = blobs.delete(fileName(name))

    /** Removes the pictures of every child. */
    fun deleteAll() {
        directory.listFiles().orEmpty()
            .filter { it.name.startsWith(PREFIX) }
            .forEach { blobs.delete(it.name) }
    }

    /** The name is written in hexadecimal, so that any name makes a safe file name. */
    private fun fileName(name: String): String =
        PREFIX + name.toByteArray().joinToString("") { "%02x".format(it) }

    private fun parse(bytes: ByteArray): List<ByteArray> = try {
        val input = DataInputStream(ByteArrayInputStream(bytes))
        List(input.readInt()) {
            val size = input.readInt()
            require(size in 0..input.available())
            ByteArray(size).also { picture -> input.readFully(picture) }
        }
    } catch (error: IOException) {
        emptyList()
    } catch (error: IllegalArgumentException) {
        emptyList()
    }

    private companion object {
        const val PREFIX = "pictures-"
    }
}
