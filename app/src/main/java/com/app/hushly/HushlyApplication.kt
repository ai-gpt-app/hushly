package com.app.hushly

import android.app.Application

/** Holds the one [AppContainer] of the process. */
internal class HushlyApplication : Application() {

    /** Created on first use. */
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
