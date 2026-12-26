package com.app.hushly.overlay

import com.app.hushly.config.Config

/** Finds which corner a touch is in. */
internal object CornerLocator {

    /** Returns the corner holding ([x], [y]) on a screen of [width] by [height], or null. */
    fun cornerAt(x: Float, y: Float, width: Int, height: Int): ScreenCorner? {
        val edgeX = width * Config.GESTURE_CORNER_RATIO
        val edgeY = height * Config.GESTURE_CORNER_RATIO
        val isLeft = x <= edgeX
        val isRight = x >= width - edgeX
        return when {
            y <= edgeY -> pick(isLeft, isRight, ScreenCorner.TopLeft, ScreenCorner.TopRight)
            y >= height - edgeY ->
                pick(isLeft, isRight, ScreenCorner.BottomLeft, ScreenCorner.BottomRight)
            else -> null
        }
    }

    private fun pick(
        isLeft: Boolean,
        isRight: Boolean,
        left: ScreenCorner,
        right: ScreenCorner,
    ): ScreenCorner? = when {
        isLeft -> left
        isRight -> right
        else -> null
    }
}
