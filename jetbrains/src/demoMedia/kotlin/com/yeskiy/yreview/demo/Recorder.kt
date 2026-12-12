package com.yeskiy.yreview.demo

import java.io.File
import java.util.concurrent.TimeUnit

/** Records the Xvfb display that DISPLAY names, one clip or one still at a time. */
object Recorder {
    private val out = File(System.getProperty("demo.out")).apply { mkdirs() }
    private val display = System.getenv("DISPLAY") ?: error("DISPLAY is not set. The recorder runs only under Xvfb.")
    private val size = "${System.getenv("DEMO_WIDTH") ?: "1280"}x${System.getenv("DEMO_HEIGHT") ?: "800"}"

    private fun grab(vararg tail: String) =
        ProcessBuilder(
            listOf("ffmpeg", "-y", "-loglevel", "error", "-f", "x11grab", "-video_size", size) + tail,
        ).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.INHERIT)

    fun clip(name: String, body: () -> Unit) {
        val ffmpeg = grab(
            "-framerate", "15", "-i", display, "-codec:v", "libx264", "-preset", "ultrafast", "-crf", "18",
            File(out, "$name.mkv").path,
        ).start()
        // ffmpeg needs a moment to open the display, so the clip starts on a still frame.
        Thread.sleep(700)
        try {
            body()
        } finally {
            Thread.sleep(900)
            ffmpeg.outputStream.apply { write('q'.code); flush() }
            ffmpeg.waitFor(30, TimeUnit.SECONDS)
        }
    }

    fun still(name: String) {
        grab("-i", display, "-frames:v", "1", File(out, "$name.png").path).start().waitFor(30, TimeUnit.SECONDS)
    }
}
