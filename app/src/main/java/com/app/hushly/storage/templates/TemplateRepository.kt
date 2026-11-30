package com.app.hushly.storage.templates

import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.storage.result.StorageResult

/** Keeps the enrolled face templates. Callers never see how or where they are stored. */
internal interface TemplateRepository {

    /** Returns the templates, NotFound if nobody is enrolled yet, or Failure if unreadable. */
    fun load(): StorageResult<EnrolledTemplates>

    /**
     * Replaces the stored templates with [templates].
     *
     * @throws IllegalArgumentException if the templates are too many or the wrong size to store
     */
    fun save(templates: EnrolledTemplates): StorageResult<Unit>

    /** Deletes all stored face data. Succeeds if there was none. */
    fun deleteAll(): StorageResult<Unit>
}