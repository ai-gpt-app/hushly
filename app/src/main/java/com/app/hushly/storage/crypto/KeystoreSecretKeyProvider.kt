package com.app.hushly.storage.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.storage.result.StorageResult
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Keeps an AES-256 key inside the Android Keystore, so the key itself never leaves secure
 * storage. The key is created on first use under [alias] and reused afterwards.
 */
internal class KeystoreSecretKeyProvider(
    private val alias: String,
    private val logger: Logger,
) : SecretKeyProvider {

    override fun key(): StorageResult<SecretKey> = try {
        StorageResult.Success(loadKey() ?: createKey())
    } catch (error: GeneralSecurityException) {
        failed(error)
    } catch (error: IOException) {
        failed(error)
    } catch (error: ProviderException) {
        failed(error)
    }

    private fun loadKey(): SecretKey? {
        val store = KeyStore.getInstance(Config.KEYSTORE_PROVIDER)
        store.load(null)
        return store.getKey(alias, null) as? SecretKey
    }

    private fun createKey(): SecretKey {
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            Config.KEYSTORE_PROVIDER,
        )
        generator.init(keySpec())
        return generator.generateKey()
    }

    private fun keySpec(): KeyGenParameterSpec {
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        return KeyGenParameterSpec.Builder(alias, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(Config.AES_KEY_BITS)
            .build()
    }

    private fun failed(error: Throwable): StorageResult<Nothing> {
        logger.error(TAG, error)
        return StorageResult.Failure
    }

    private companion object {
        const val TAG = "KeystoreKeyProvider"
    }
}