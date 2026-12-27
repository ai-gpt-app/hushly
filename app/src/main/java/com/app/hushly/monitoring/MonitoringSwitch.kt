package com.app.hushly.monitoring

import android.content.Context

/** Remembers whether the parent wants monitoring to be on. */
internal class MonitoringSwitch(context: Context) {

    private val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var isWanted: Boolean
        get() = preferences.getBoolean(KEY, false)
        set(value) = preferences.edit().putBoolean(KEY, value).apply()

    private companion object {
        const val FILE = "monitoring"
        const val KEY = "wanted"
    }
}
