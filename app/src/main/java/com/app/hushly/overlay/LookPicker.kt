package com.app.hushly.overlay

import com.app.hushly.config.Config
import kotlin.random.Random

/** Picks broken screens at random, never the same style and variant twice in a row. */
internal class LookPicker(private val random: Random = Random.Default) {

    private val all = BrokenStyle.entries.flatMap { style ->
        List(Config.VARIANTS_PER_STYLE) { style to it }
    }
    private var last: Pair<BrokenStyle, Int>? = null

    /** Returns the next look. */
    fun next(): BrokenLook {
        val choice = all.filter { it != last }.random(random)
        last = choice
        return BrokenLook(choice.first, choice.second, random.nextInt())
    }
}
