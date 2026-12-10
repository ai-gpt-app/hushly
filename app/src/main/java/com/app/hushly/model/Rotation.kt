package com.app.hushly.model

/** Returns true when this angle is a supported quarter turn. */
internal fun Int.isQuarterTurn(): Boolean = this in setOf(0, 90, 180, 270)

