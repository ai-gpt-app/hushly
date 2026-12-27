package com.app.hushly.storage.children

import com.app.hushly.logger.NoOpLogger
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PictureRepositoryTest {

    private val repository = PictureRepository(
        File("unused"),
        FakeBlobStorage(),
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), NoOpLogger),
    )

    @Test
    fun `saved pictures come back until deleted`() {
        repository.save("Asha/..", listOf(byteArrayOf(1, 2), byteArrayOf(3)))
        assertArrayEquals(byteArrayOf(1, 2), repository.load("Asha/..").first())
        repository.delete("Asha/..")
        assertTrue(repository.load("Asha/..").isEmpty())
    }
}
