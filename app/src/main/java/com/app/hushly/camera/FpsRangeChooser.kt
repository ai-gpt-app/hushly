package com.app.hushly.camera

/** Picks the slowest frame rate range the camera offers, to save battery. */
internal object FpsRangeChooser {

    /**
     * Returns the range with the lowest top rate, or null if [available] is empty. Among
     * equal top rates, the range with the lowest bottom rate wins.
     */
    fun choose(available: List<IntRange>): IntRange? =
        available.minWithOrNull(compareBy({ it.last }, { it.first }))
}