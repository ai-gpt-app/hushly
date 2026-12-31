package com.app.hushly.monitoring

import android.content.Context

/** Whether the parent has agreed to what the app does. */
internal class ParentChoices(context: Context) {

    private val preferences = context.getSharedPreferences("choices", Context.MODE_PRIVATE)

    var hasConsented: Boolean
        get() = preferences.getBoolean(CONSENT, false)
        set(value) = preferences.edit().putBoolean(CONSENT, value).apply()

    private companion object {
        const val CONSENT = "consent"
    }
}
