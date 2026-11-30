package com.app.hushly.policy

/** Supplies the parent's current settings. The storage module provides the real one. */
internal fun interface PolicySettingsSource {

    /** Returns the settings as they are right now. */
    fun current(): PolicySettings
}