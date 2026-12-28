package com.app.hushly.matching

import com.app.hushly.config.Config
import com.app.hushly.model.FeatureVector

/**
 * Chi-square distance that ignores the corner cells of the face grid. They mostly show hair
 * and the room behind, which change from place to place. Vectors of other sizes are compared
 * whole.
 */
internal object FaceAreaDistance : DistanceMetric {

    private const val SIDE = Config.GRID_CELLS_PER_SIDE

    override fun distance(first: FeatureVector, second: FeatureVector): Float =
        ChiSquareDistance.distance(withoutCorners(first), withoutCorners(second))

    private fun withoutCorners(vector: FeatureVector): FeatureVector {
        if (vector.size != Config.FEATURE_VECTOR_SIZE) return vector
        return FeatureVector(
            FloatArray(vector.size) { index ->
                if (isCorner(index / Config.LBP_BIN_COUNT)) 0f else vector.valueAt(index)
            },
        )
    }

    /** A corner is the corner cell and its two neighbours along the edges. */
    private fun isCorner(cell: Int): Boolean {
        val column = cell % SIDE
        val row = cell / SIDE
        return minOf(column, SIDE - 1 - column) + minOf(row, SIDE - 1 - row) <= 1
    }
}
