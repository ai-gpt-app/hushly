package com.app.hushly.storage.settings

import com.app.hushly.policy.PolicySettings
import com.app.hushly.policy.PolicySettingsSource
import com.app.hushly.storage.result.StorageResult

/** Keeps the settings a parent can edit. The policy reads them through [PolicySettingsSource]. */
internal interface SettingsRepository : PolicySettingsSource {

    /**
     * Returns the saved settings. If none are saved, or they cannot be read, returns the
     * defaults from Config instead, so this never fails.
     */
    override fun current(): PolicySettings

    /** Replaces the saved settings with [settings]. The caller must have checked the PIN. */
    fun save(settings: PolicySettings): StorageResult<Unit>
}