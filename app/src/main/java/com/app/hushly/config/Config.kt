package com.app.hushly.config

/**
 * Application-wide timing configuration.
 */
object Config {
    /** Minimum allowed child limit in minutes. */
    const val MIN_CHILD_LIMIT_MINUTES = 1

    /** Default child limit in minutes. */
    const val DEFAULT_CHILD_LIMIT_MINUTES = 5

    /** Default cooldown in minutes. */
    const val DEFAULT_COOLDOWN_MINUTES = 10

    /** Number of milliseconds in one minute. */
    const val MILLIS_PER_MINUTE = 60_000L
}
