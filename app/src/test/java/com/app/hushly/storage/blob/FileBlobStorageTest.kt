package com.app.hushly.storage.blob

import com.app.hushly.logger.NoOpLogger
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FileBlobStorageTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val bytes = byteArrayOf(9, 8, 7)

    private fun storage(directory: File = folder.root) = FileBlobStorage(directory, NoOpLogger)

    @Test
    fun `reading a missing blob gives NotFound`() {
        assertEquals(StorageResult.NotFound, storage().read("a.bin"))
    }

    @Test
    fun `a written blob can be read back`() {
        val storage = storage()
        storage.write("a.bin", bytes)
        assertArrayEquals(bytes, storage.read("a.bin").successValue())
    }

    @Test
    fun `writing again replaces the old bytes`() {
        val storage = storage()
        storage.write("a.bin", bytes)
        storage.write("a.bin", byteArrayOf(1))
        assertArrayEquals(byteArrayOf(1), storage.read("a.bin").successValue())
    }

    @Test
    fun `no temporary file is left behind`() {
        storage().write("a.bin", bytes)
        assertEquals(listOf("a.bin"), folder.root.list().orEmpty().toList())
    }

    @Test
    fun `the storage directory is created when missing`() {
        val storage = storage(File(folder.root, "sub/dir"))
        assertEquals(StorageResult.Success(Unit), storage.write("a.bin", bytes))
        assertArrayEquals(bytes, storage.read("a.bin").successValue())
    }

    @Test
    fun `a deleted blob is gone`() {
        val storage = storage()
        storage.write("a.bin", bytes)
        assertEquals(StorageResult.Success(Unit), storage.delete("a.bin"))
        assertEquals(StorageResult.NotFound, storage.read("a.bin"))
    }

    @Test
    fun `deleting a missing blob succeeds`() {
        assertEquals(StorageResult.Success(Unit), storage().delete("a.bin"))
    }

    @Test
    fun `writing fails when the directory cannot be created`() {
        val blocker = folder.newFile("blocker")
        assertEquals(StorageResult.Failure, storage(blocker).write("a.bin", bytes))
    }

    @Test
    fun `names that could leave the directory are rejected`() {
        val storage = storage()
        listOf("", ".", "..", "../x", "a/b", "a\\b").forEach { name ->
            assertThrows(IllegalArgumentException::class.java) { storage.read(name) }
            assertThrows(IllegalArgumentException::class.java) { storage.write(name, bytes) }
            assertThrows(IllegalArgumentException::class.java) { storage.delete(name) }
        }
    }
}