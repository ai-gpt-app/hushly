package com.app.hushly.features

import com.app.hushly.config.Config
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage

/**
 * Describes a face with one uniform-LBP histogram per cell of an 8x8 grid.
 *
 * The usable pixels (all except the 1-pixel border) are spread over the grid in
 * proportion, so cell sizes differ by at most one pixel. Each histogram is divided by the
 * cell's pixel count. A cell with no pixels, which happens only for very small images,
 * gives zeros.
 */
internal class UniformLbpExtractor : FeatureExtractor {

    /**
     * Returns a vector of [Config.FEATURE_VECTOR_SIZE] values.
     *
     * @throws IllegalArgumentException if [face] is smaller than 3x3 pixels
     */
    override fun extract(face: GrayImage): FeatureVector {
        require(isLargeEnough(face)) { "Face image must be at least 3x3 pixels" }
        val counts = CellCounts()
        for (y in Config.LBP_BORDER until face.height - Config.LBP_BORDER) {
            countRow(face, y, counts)
        }
        return FeatureVector(counts.toNormalisedValues())
    }

    private fun isLargeEnough(face: GrayImage): Boolean =
        face.width >= Config.LBP_MIN_IMAGE_SIDE && face.height >= Config.LBP_MIN_IMAGE_SIDE

    private fun countRow(face: GrayImage, y: Int, counts: CellCounts) {
        for (x in Config.LBP_BORDER until face.width - Config.LBP_BORDER) {
            val bin = UniformPatternMapper.binFor(LbpCodeCalculator.codeAt(face, x, y))
            counts.add(cellOf(face, x, y), bin)
        }
    }

    private fun cellOf(face: GrayImage, x: Int, y: Int): Int {
        val border = 2 * Config.LBP_BORDER
        val column = gridIndex(x - Config.LBP_BORDER, face.width - border)
        val row = gridIndex(y - Config.LBP_BORDER, face.height - border)
        return row * Config.GRID_CELLS_PER_SIDE + column
    }

    private fun gridIndex(offset: Int, usableSize: Int): Int =
        offset * Config.GRID_CELLS_PER_SIDE / usableSize

    /** Counts LBP bins per cell. Created and used inside one call to [extract]. */
    private class CellCounts {
        private val binCounts = IntArray(Config.FEATURE_VECTOR_SIZE)
        private val pixelCounts = IntArray(Config.GRID_CELL_COUNT)

        fun add(cell: Int, bin: Int) {
            binCounts[cell * Config.LBP_BIN_COUNT + bin]++
            pixelCounts[cell]++
        }

        fun toNormalisedValues(): FloatArray = FloatArray(binCounts.size) { index ->
            val pixels = pixelCounts[index / Config.LBP_BIN_COUNT]
            if (pixels == 0) 0f else binCounts[index] / pixels.toFloat()
        }
    }
}