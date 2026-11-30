package com.app.hushly.storage.templates

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen

/**
 * Stores templates as one encrypted file. Unreadable data is reported as Failure, and the
 * caller treats that as "not enrolled", so the app does nothing.
 */
internal class EncryptedTemplateRepository(
    private val blobs: BlobStorage,
    private val cipher: BlobCipher,
    private val logger: Logger,
) : TemplateRepository {

    override fun load(): StorageResult<EnrolledTemplates> =
        blobs.read(Config.TEMPLATES_FILE_NAME)
            .andThen { sealed -> cipher.decrypt(sealed) }
            .andThen { plain -> deserialize(plain) }

    override fun save(templates: EnrolledTemplates): StorageResult<Unit> =
        cipher.encrypt(TemplateSerializer.serialize(templates))
            .andThen { sealed -> blobs.write(Config.TEMPLATES_FILE_NAME, sealed) }

    override fun deleteAll(): StorageResult<Unit> = blobs.delete(Config.TEMPLATES_FILE_NAME)

    private fun deserialize(plain: ByteArray): StorageResult<EnrolledTemplates> {
        val result = TemplateSerializer.deserialize(plain)
        if (result == StorageResult.Failure) logger.debug(TAG, UNREADABLE_MESSAGE)
        return result
    }

    private companion object {
        const val TAG = "TemplateRepository"

        /** Fixed text, so no face data can ever end up in the log. */
        const val UNREADABLE_MESSAGE = "Stored templates are unreadable"
    }
}