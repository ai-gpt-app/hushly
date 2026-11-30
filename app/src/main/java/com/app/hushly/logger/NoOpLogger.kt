package com.app.hushly.logger

/** Logger that discards everything. Used in tests and wherever logging is disabled. */
internal object NoOpLogger : Logger {

    override fun debug(tag: String, message: String) = Unit

    override fun error(tag: String, error: Throwable) = Unit
}