package com.app.hushly.logger

import android.util.Log

/**
 * Writes to the Android log. Debug messages are written only if [isDebugEnabled]. Of an error
 * only its type is written, because messages may hold private data.
 */
internal class AndroidLogger(private val isDebugEnabled: Boolean) : Logger {

    override fun debug(tag: String, message: String) {
        if (isDebugEnabled) Log.d(tag, message)
    }

    override fun error(tag: String, error: Throwable) {
        Log.e(tag, error.javaClass.simpleName)
    }
}
