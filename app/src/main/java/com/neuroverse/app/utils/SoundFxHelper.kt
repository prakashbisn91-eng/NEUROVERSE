package com.neuroverse.app.utils

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight, zero-bloat synthesized audio feedback engine (Duolingo-style chimes)
 * that respects the user's Settings Sound/TTS toggle.
 */
object SoundFxHelper {

    @Volatile
    var enabled: Boolean = true

    private fun playTone(toneType: Int, durationMs: Int) {
        if (!enabled) return
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            tg.startTone(toneType, durationMs)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                { runCatching { tg.release() } },
                (durationMs + 120).toLong()
            )
        }
    }

    fun playCorrect() {
        playTone(ToneGenerator.TONE_PROP_ACK, 140)
    }

    fun playWrong() {
        playTone(ToneGenerator.TONE_PROP_NACK, 180)
    }

    fun playClick() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 50)
    }

    fun playVictory() {
        playTone(ToneGenerator.TONE_PROP_BEEP2, 260)
    }
}
