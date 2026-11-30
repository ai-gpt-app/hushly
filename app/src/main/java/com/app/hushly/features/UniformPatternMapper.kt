package com.app.hushly.features

import com.app.hushly.config.Config

/**
 * Maps an 8-bit LBP code to one of [Config.LBP_BIN_COUNT] histogram bins.
 *
 * Uniform codes (at most two circular 0/1 switches) get bins 0 to 57 in ascending code
 * order. Every other code shares the last bin.
 */
internal object UniformPatternMapper {

    private val binByCode: List<Int> = buildBinTable()

    /**
     * Returns the bin for [code].
     *
     * @throws IllegalArgumentException if [code] is not in 0 until [Config.LBP_CODE_COUNT]
     */
    fun binFor(code: Int): Int {
        require(code in 0 until Config.LBP_CODE_COUNT) { "LBP code out of range" }
        return binByCode[code]
    }

    private fun buildBinTable(): List<Int> {
        val uniformCodes = (0 until Config.LBP_CODE_COUNT).filter { isUniform(it) }
        return (0 until Config.LBP_CODE_COUNT).map { code ->
            val bin = uniformCodes.indexOf(code)
            if (bin >= 0) bin else Config.LBP_NON_UNIFORM_BIN
        }
    }

    private fun isUniform(code: Int): Boolean =
        countCircularTransitions(code) <= Config.MAX_UNIFORM_TRANSITIONS

    private fun countCircularTransitions(code: Int): Int =
        (0 until Config.LBP_NEIGHBOUR_COUNT).count { index ->
            val nextIndex = (index + 1) % Config.LBP_NEIGHBOUR_COUNT
            bitAt(code, index) != bitAt(code, nextIndex)
        }

    private fun bitAt(code: Int, index: Int): Int = (code shr index) and 1
}