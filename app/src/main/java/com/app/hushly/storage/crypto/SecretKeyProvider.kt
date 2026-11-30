package com.app.hushly.storage.crypto

import com.app.hushly.storage.result.StorageResult
import javax.crypto.SecretKey

/** Supplies the key that protects all stored data. */
internal interface SecretKeyProvider {

    /** Returns the key, or Failure if it cannot be created or loaded. Never returns NotFound. */
    fun key(): StorageResult<SecretKey>
}