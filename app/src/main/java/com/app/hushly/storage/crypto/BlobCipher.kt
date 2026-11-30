package com.app.hushly.storage.crypto

import com.app.hushly.storage.result.StorageResult

/** Encrypts and decrypts blocks of bytes. A sealed block can be read back only by this cipher. */
internal interface BlobCipher {

    /** Returns [plain] sealed with a fresh random IV, or Failure. */
    fun encrypt(plain: ByteArray): StorageResult<ByteArray>

    /** Returns the original bytes of [sealed], or Failure if it is damaged, altered or foreign. */
    fun decrypt(sealed: ByteArray): StorageResult<ByteArray>
}