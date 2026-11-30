package com.app.hushly.logger

import org.junit.Test

class NoOpLoggerTest {

    @Test
    fun `debug accepts a message without throwing`() {
        NoOpLogger.debug("TestTag", "message")
    }

    @Test
    fun `error accepts a throwable without throwing`() {
        NoOpLogger.error("TestTag", IllegalStateException("failure"))
    }
}