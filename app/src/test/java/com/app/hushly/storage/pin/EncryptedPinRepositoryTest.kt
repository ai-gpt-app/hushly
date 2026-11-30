package com.app.hushly.storage.pin

import com.app.hushly.clock.FakeClock
import com.app.hushly.config.Config
import com.app.hushly.logger.RecordingLogger
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.SecureRandom

class EncryptedPinRepositoryTest {

    private val blobs = FakeBlobStorage()
    private val clock = FakeClock()
    private val logger = RecordingLogger()
    private val cipher = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), RecordingLogger())
    private val repository = newRepository()

    private fun newRepository(
        storage: BlobStorage = blobs,
        blobCipher: BlobCipher = cipher,
    ) = EncryptedPinRepository(
        storage,
        blobCipher,
        Pbkdf2PinHasher(RecordingLogger(), 1_000),
        PinAttemptPolicy(clock),
        SecureRandom(),
        logger,
    )

    private fun pin(text: String) = text.toCharArray()

    private fun storedRecord(): PinRecord {
        val sealed = blobs.files.getValue(Config.PIN_FILE_NAME)
        return PinRecordSerializer.deserialize(cipher.decrypt(sealed).successValue()).successValue()
    }

    private fun lockOut() {
        repeat(5) { repository.verify(pin("0000")) }
    }

    @Test
    fun `no PIN is set at first`() {
        assertFalse(repository.isSet())
        assertEquals(PinCheckResult.NotSet, repository.verify(pin("1234")))
    }

    @Test
    fun `setting a PIN makes it set`() {
        assertEquals(StorageResult.Success(Unit), repository.setPin(pin("1234")))
        assertTrue(repository.isSet())
    }

    @Test
    fun `the right PIN is correct`() {
        repository.setPin(pin("1234"))
        assertEquals(PinCheckResult.Correct, repository.verify(pin("1234")))
    }

    @Test
    fun `a wrong PIN reports the attempts left`() {
        repository.setPin(pin("1234"))
        assertEquals(PinCheckResult.Wrong(4), repository.verify(pin("0000")))
    }

    @Test
    fun `attempts count down and the fifth wrong PIN locks for a minute`() {
        repository.setPin(pin("1234"))
        assertEquals(PinCheckResult.Wrong(4), repository.verify(pin("0000")))
        assertEquals(PinCheckResult.Wrong(3), repository.verify(pin("0000")))
        assertEquals(PinCheckResult.Wrong(2), repository.verify(pin("0000")))
        assertEquals(PinCheckResult.Wrong(1), repository.verify(pin("0000")))
        assertEquals(PinCheckResult.LockedOut(60_000L), repository.verify(pin("0000")))
    }

    @Test
    fun `the right PIN is refused during a lockout`() {
        repository.setPin(pin("1234"))
        lockOut()
        assertEquals(PinCheckResult.LockedOut(60_000L), repository.verify(pin("1234")))
        clock.advanceMillis(30_000L)
        assertEquals(PinCheckResult.LockedOut(30_000L), repository.verify(pin("1234")))
    }

    @Test
    fun `the right PIN works again once the lockout ends`() {
        repository.setPin(pin("1234"))
        lockOut()
        clock.advanceMinutes(1)
        assertEquals(PinCheckResult.Correct, repository.verify(pin("1234")))
    }

    @Test
    fun `a wrong PIN right after a lockout ends locks for twice as long`() {
        repository.setPin(pin("1234"))
        lockOut()
        clock.advanceMinutes(1)
        assertEquals(PinCheckResult.LockedOut(120_000L), repository.verify(pin("0000")))
    }

    @Test
    fun `a correct PIN resets the failure count`() {
        repository.setPin(pin("1234"))
        repeat(3) { repository.verify(pin("0000")) }
        repository.verify(pin("1234"))
        assertEquals(PinCheckResult.Wrong(4), repository.verify(pin("0000")))
    }

    @Test
    fun `a lockout survives a new repository instance`() {
        repository.setPin(pin("1234"))
        lockOut()
        assertEquals(PinCheckResult.LockedOut(60_000L), newRepository().verify(pin("1234")))
    }

    @Test
    fun `setting a new PIN clears an earlier lockout`() {
        repository.setPin(pin("1234"))
        lockOut()
        repository.setPin(pin("5678"))
        assertEquals(PinCheckResult.Correct, repository.verify(pin("5678")))
    }

    @Test
    fun `the stored file is encrypted and has the expected size`() {
        repository.setPin(pin("1234"))
        val stored = blobs.files.getValue(Config.PIN_FILE_NAME)
        assertEquals(1 + 12 + 64 + 16, stored.size)
    }

    @Test
    fun `each new PIN gets its own salt`() {
        repository.setPin(pin("1234"))
        val first = storedRecord().credential.salt
        repository.setPin(pin("1234"))
        assertFalse(first.contentEquals(storedRecord().credential.salt))
    }

    @Test
    fun `setting a PIN wipes the array`() {
        val array = pin("1234")
        repository.setPin(array)
        assertTrue(array.all { it == '\u0000' })
    }

    @Test
    fun `verifying a PIN wipes the array`() {
        repository.setPin(pin("1234"))
        val array = pin("1234")
        repository.verify(array)
        assertTrue(array.all { it == '\u0000' })
    }

    @Test
    fun `a PIN of the wrong format is rejected, wiped and not stored`() {
        val array = pin("12")
        assertThrows(IllegalArgumentException::class.java) { repository.setPin(array) }
        assertTrue(array.all { it == '\u0000' })
        assertFalse(repository.isSet())
    }

    @Test
    fun `altered stored bytes make the PIN unavailable`() {
        repository.setPin(pin("1234"))
        val stored = blobs.files.getValue(Config.PIN_FILE_NAME)
        stored[stored.size - 1] = (stored.last() + 1).toByte()
        assertEquals(PinCheckResult.Unavailable, repository.verify(pin("1234")))
    }

    @Test
    fun `a record sealed with another key is unavailable`() {
        repository.setPin(pin("1234"))
        val other = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(2)), RecordingLogger())
        assertEquals(PinCheckResult.Unavailable, newRepository(blobCipher = other).verify(pin("1234")))
    }

    @Test
    fun `valid encryption of garbage is unavailable and logs only a fixed message`() {
        blobs.files[Config.PIN_FILE_NAME] = cipher.encrypt(byteArrayOf(1, 2, 3)).successValue()
        assertEquals(PinCheckResult.Unavailable, repository.verify(pin("1234")))
        assertEquals(listOf("Stored PIN record is unreadable"), logger.debugMessages)
    }

    @Test
    fun `failing storage fails setting, makes verifying unavailable and counts as set`() {
        blobs.isFailing = true
        assertEquals(StorageResult.Failure, repository.setPin(pin("1234")))
        assertEquals(PinCheckResult.Unavailable, repository.verify(pin("1234")))
        assertTrue(repository.isSet())
    }

    @Test
    fun `a wrong PIN that cannot be saved is unavailable and not counted`() {
        repository.setPin(pin("1234"))
        blobs.isWriteFailing = true
        assertEquals(PinCheckResult.Unavailable, repository.verify(pin("0000")))
        blobs.isWriteFailing = false
        assertEquals(PinCheckResult.Wrong(4), repository.verify(pin("0000")))
    }

    @Test
    fun `a correct PIN is accepted even if the reset cannot be saved`() {
        repository.setPin(pin("1234"))
        repeat(2) { repository.verify(pin("0000")) }
        blobs.isWriteFailing = true
        assertEquals(PinCheckResult.Correct, repository.verify(pin("1234")))
        blobs.isWriteFailing = false
        assertEquals(PinCheckResult.Wrong(2), repository.verify(pin("0000")))
    }
}