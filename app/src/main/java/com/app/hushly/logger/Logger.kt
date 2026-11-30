package com.app.hushly.logger

/**
 * Single entry point for logging. Callers must never pass face data, templates,
 * PINs or camera frames, because log output can leave the device.
 */
internal interface Logger {

    /** Logs a debug [message] under [tag]. Implementations drop it in release builds. */
    fun debug(tag: String, message: String)

    /**
     * Logs a failure under [tag]. Implementations record only the type of [error],
     * never its message, because messages can contain sensitive values.
     */
    fun error(tag: String, error: Throwable)
}