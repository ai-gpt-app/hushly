package com.app.hushly.policy

/** Test settings source whose value a test can change at any time. */
internal class FakePolicySettingsSource(var settings: PolicySettings) : PolicySettingsSource {

    override fun current(): PolicySettings = settings
}