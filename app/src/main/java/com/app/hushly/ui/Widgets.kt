package com.app.hushly.ui

import android.content.Context
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

internal fun Context.label(content: String): TextView = TextView(this).apply {
    text = content
    textSize = 18f
    setPadding(0, dp(12), 0, dp(4))
}

internal fun Context.button(content: String, action: () -> Unit): Button = Button(this).apply {
    text = content
    setOnClickListener { action() }
}

internal fun Context.field(hintText: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText =
    EditText(this).apply {
        hint = hintText
        inputType = type
    }
