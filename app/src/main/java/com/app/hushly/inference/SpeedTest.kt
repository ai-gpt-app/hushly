package com.app.hushly.inference

import java.util.concurrent.Executors

/** TEMPORARY. Times loading SFace and running it on a blank image. */
internal object SpeedTest {

    private const val RUNS = 5
    private const val SIDE = 112
    private const val CHANNELS = 3
    private const val NANOS_PER_MILLI = 1_000_000L

    /** Returns the timings in words. It takes a while, so call it off the main thread. */
    fun run(model: ByteArray): String {
        val threads = Runtime.getRuntime().availableProcessors()
        val pool = Executors.newFixedThreadPool(threads)
        try {
            val started = System.nanoTime()
            val network = Network(OnnxModel.parse(model), pool)
            val load = (System.nanoTime() - started) / NANOS_PER_MILLI
            val image = Tensor(
                intArrayOf(1, CHANNELS, SIDE, SIDE),
                FloatArray(CHANNELS * SIDE * SIDE),
            )
            val times = List(RUNS) { time(network, image) }
            return "Load $load ms. One face: fastest ${times.min()} ms, " +
                "slowest ${times.max()} ms, on $threads cores."
        } finally {
            pool.shutdown()
        }
    }

    private fun time(network: Network, image: Tensor): Long {
        val started = System.nanoTime()
        network.run(image)
        return (System.nanoTime() - started) / NANOS_PER_MILLI
    }
}
