package com.app.hushly.ui

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.app.hushly.R

/** Temporary launch screen. Replaced by the real home screen in the ui module. */
internal class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(createTitleView())
    }

    private fun createTitleView(): TextView =
        TextView(this).apply { text = getString(R.string.app_name) }
}