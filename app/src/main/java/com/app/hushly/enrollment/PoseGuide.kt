package com.app.hushly.enrollment

/** Chooses the pose to ask for next. */
internal object PoseGuide {

    /**
     * Returns the hint after [count] accepted samples. The hints repeat in order.
     *
     * @throws IllegalArgumentException if [count] is negative
     */
    fun hintFor(count: Int): PoseHint {
        require(count >= 0) { "Count must not be negative" }
        return PoseHint.entries[count % PoseHint.entries.size]
    }
}
