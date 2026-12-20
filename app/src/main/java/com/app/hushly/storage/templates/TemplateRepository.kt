package com.app.hushly.storage.templates

import com.app.hushly.matching.ChildTemplates
import com.app.hushly.storage.result.StorageResult

/** Keeps the enrolled child's face templates. Callers never see how or where they are stored. */
internal interface TemplateRepository {

    /** Returns the templates, NotFound if no child is enrolled yet, or Failure if unreadable. */
    fun load(): StorageResult<ChildTemplates>

    /**
     * Replaces the stored templates with [templates].
     *
     * @throws IllegalArgumentException if the templates are too many or the wrong size to store
     */
    fun save(templates: ChildTemplates): StorageResult<Unit>

    /** Deletes all stored face data. Succeeds if there was none. */
    fun deleteAll(): StorageResult<Unit>
}