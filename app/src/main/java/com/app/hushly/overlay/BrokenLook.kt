package com.app.hushly.overlay

/** The kinds of damage. */
internal enum class BrokenStyle { Shattered, InkLeak, ColourLines, DeadPanel, Glitch }

/** One broken screen: its [style], a [variant] of it, and a [seed] that places the damage. */
internal data class BrokenLook(val style: BrokenStyle, val variant: Int, val seed: Int)
