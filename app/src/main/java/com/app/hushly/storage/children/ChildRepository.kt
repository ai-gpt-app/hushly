package com.app.hushly.storage.children

import com.app.hushly.config.Config
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.TemplateRepository
import com.app.hushly.storage.templates.TemplateSerializer
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/** The enrolled children, kept in one encrypted file. Names are unique. */
internal class ChildRepository(private val blobs: BlobStorage, private val cipher: BlobCipher) {

    /** Returns every child. No file gives an empty list. */
    fun load(): StorageResult<List<ChildProfile>> {
        val sealed = when (val read = blobs.read(Config.CHILDREN_FILE_NAME)) {
            is StorageResult.Success -> read.value
            StorageResult.NotFound -> return StorageResult.Success(emptyList())
            StorageResult.Failure -> return StorageResult.Failure
        }
        val plain = cipher.decrypt(sealed) as? StorageResult.Success
            ?: return StorageResult.Failure
        return parse(plain.value)
    }

    /** Removes the child called [name], keeping the others. */
    fun delete(name: String): StorageResult<Unit> {
        val loaded = load() as? StorageResult.Success ?: return StorageResult.Failure
        return write(loaded.value.filterNot { it.name == name })
    }

    /** Removes every child, even if the file cannot be read. */
    fun deleteAll(): StorageResult<Unit> = blobs.delete(Config.CHILDREN_FILE_NAME)

    /** A view of the samples of the child called [name], used to enroll that child. */
    fun templatesFor(name: String): TemplateRepository = object : TemplateRepository {
        override fun load(): StorageResult<ChildTemplates> {
            val loaded = this@ChildRepository.load() as? StorageResult.Success
                ?: return StorageResult.Failure
            val child = loaded.value.find { it.name == name } ?: return StorageResult.NotFound
            return StorageResult.Success(child.templates)
        }

        override fun save(templates: ChildTemplates) = put(ChildProfile(name, templates))

        override fun deleteAll() = delete(name)
    }

    /** Adds [child], replacing one of the same name. Fails beyond [Config.MAX_CHILDREN]. */
    private fun put(child: ChildProfile): StorageResult<Unit> {
        val loaded = load() as? StorageResult.Success ?: return StorageResult.Failure
        val next = loaded.value.filterNot { it.name == child.name } + child
        return if (next.size > Config.MAX_CHILDREN) StorageResult.Failure else write(next)
    }

    private fun write(children: List<ChildProfile>): StorageResult<Unit> {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(children.size)
            children.forEach { writeChild(output, it) }
        }
        val sealed = cipher.encrypt(buffer.toByteArray()) as? StorageResult.Success
            ?: return StorageResult.Failure
        return blobs.write(Config.CHILDREN_FILE_NAME, sealed.value)
    }

    private fun writeChild(output: DataOutputStream, child: ChildProfile) {
        val samples = TemplateSerializer.serialize(child.templates)
        output.writeUTF(child.name)
        output.writeInt(samples.size)
        output.write(samples)
    }

    private fun parse(bytes: ByteArray): StorageResult<List<ChildProfile>> = try {
        val input = DataInputStream(ByteArrayInputStream(bytes))
        val count = input.readInt()
        require(count in 0..Config.MAX_CHILDREN)
        StorageResult.Success(List(count) { readChild(input) })
    } catch (error: IOException) {
        StorageResult.Failure
    } catch (error: IllegalArgumentException) {
        StorageResult.Failure
    }

    private fun readChild(input: DataInputStream): ChildProfile {
        val name = input.readUTF()
        val size = input.readInt()
        require(size in 0..input.available())
        val samples = ByteArray(size).also { input.readFully(it) }
        val templates = TemplateSerializer.deserialize(samples) as? StorageResult.Success
        return ChildProfile(name, requireNotNull(templates).value)
    }
}
