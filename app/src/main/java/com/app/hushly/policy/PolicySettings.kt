package com.app.hushly.policy

import com.app.hushly.config.Config

/**
 * The values a parent can edit in settings.
 *
 * @param childLimitMinutes minutes of continuous use before the camera check starts, at least
 *     [Config.MIN_CHILD_LIMIT_MINUTES]. There is no upper limit.
 * @param cooldownMinutes minutes to wait after the parent removes the overlay, at least
 *     [Config.MIN_COOLDOWN_MINUTES]
 * @throws IllegalArgumentException if a value is below its minimum
 */
internal data class PolicySettings(val childLimitMinutes: Int, val cooldownMinutes: Int) {

    init {
        require(childLimitMinutes >= Config.MIN_CHILD_LIMIT_MINUTES) { "Limit is too low" }
        require(cooldownMinutes >= Config.MIN_COOLDOWN_MINUTES) { "Cooldown is too low" }
    }
}