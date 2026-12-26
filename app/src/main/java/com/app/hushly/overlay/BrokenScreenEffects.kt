package com.app.hushly.overlay

import android.content.Context
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import com.app.hushly.config.Config

/** The vibration of the break, and the silencing of other apps while the screen is broken. */
internal class BrokenScreenEffects(context: Context) {

    private val audio = context.getSystemService(AudioManager::class.java)
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private val focus =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).build()

    fun start() {
        audio.requestAudioFocus(focus)
        vibrator.vibrate(
            VibrationEffect.createOneShot(
                Config.VIBRATION_MILLIS,
                VibrationEffect.DEFAULT_AMPLITUDE,
            ),
        )
    }

    fun stop() {
        audio.abandonAudioFocusRequest(focus)
    }
}
