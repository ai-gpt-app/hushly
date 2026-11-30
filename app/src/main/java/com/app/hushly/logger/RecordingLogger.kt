package com.app.hushly.logger

/** Test logger that remembers the debug messages and the type name of each error. */
internal class RecordingLogger : Logger {

    val debugMessages: MutableList<String> = mutableListOf()
    val errorTypes: MutableList<String> = mutableListOf()

    override fun debug(tag: String, message: String) {
        debugMessages.add(message)
    }

    override fun error(tag: String, error: Throwable) {
        errorTypes.add(error.javaClass.simpleName)
    }
}