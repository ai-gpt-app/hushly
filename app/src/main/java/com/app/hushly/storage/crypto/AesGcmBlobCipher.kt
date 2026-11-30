package com.app.hushly.storage.crypto

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM encryption. The provider picks a new random IV for every encryption, and a
 * sealed block is laid out as: one version byte, the IV, then the ciphertext with its
 * authentication tag. Any change to a sealed block makes decryption fail.
 */
internal class AesGcmBlobCipher(
    private val keys: SecretKeyProvider,
    private val logger: Logger,
) : BlobCipher {

    override fun encrypt(plain: ByteArray): StorageResult<ByteArray> =
        keys.key().andThen { key -> encryptWith(key, plain) }

    override fun decrypt(sealed: ByteArray): StorageResult<ByteArray> =
        keys.key().andThen { key -> decryptWith(key, sealed) }

    private fun encryptWith(key: SecretKey, plain: ByteArray): StorageResult<ByteArray> = try {
        val cipher = Cipher.getInstance(Config.AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv: ByteArray? = cipher.iv
        seal(iv, cipher.doFinal(plain))
    } catch (error: GeneralSecurityException) {
        failed(error)
    }

    private fun seal(iv: ByteArray?, encrypted: ByteArray): StorageResult<ByteArray> =
        if (iv != null && iv.size == Config.GCM_IV_BYTES) {
            StorageResult.Success(byteArrayOf(Config.SEALED_FORMAT_VERSION) + iv + encrypted)
        } else {
            StorageResult.Failure
        }

    private fun decryptWith(key: SecretKey, sealed: ByteArray): StorageResult<ByteArray> {
        if (!isWellFormed(sealed)) return StorageResult.Failure
        return try {
            val cipher = Cipher.getInstance(Config.AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpecOf(sealed))
            val size = sealed.size - CIPHERTEXT_START
            StorageResult.Success(cipher.doFinal(sealed, CIPHERTEXT_START, size))
        } catch (error: GeneralSecurityException) {
            failed(error)
        }
    }

    private fun ivSpecOf(sealed: ByteArray): GCMParameterSpec =
        GCMParameterSpec(Config.GCM_TAG_BITS, sealed, IV_START, Config.GCM_IV_BYTES)

    private fun isWellFormed(sealed: ByteArray): Boolean =
        sealed.size >= CIPHERTEXT_START + TAG_BYTES && sealed[0] == Config.SEALED_FORMAT_VERSION

    private fun failed(error: Throwable): StorageResult<Nothing> {
        logger.error(TAG, error)
        return StorageResult.Failure
    }

    private companion object {
        const val TAG = "AesGcmBlobCipher"

        /** The IV follows the one version byte. */
        const val IV_START = 1
        const val CIPHERTEXT_START = IV_START + Config.GCM_IV_BYTES
        const val TAG_BYTES = Config.GCM_TAG_BITS / Config.BITS_PER_BYTE
    }
}