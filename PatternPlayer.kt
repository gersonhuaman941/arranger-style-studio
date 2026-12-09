package com.gerson.arrangerstylestudio.audio

import android.media.AudioManager
import android.media.ToneGenerator
import com.gerson.arrangerstylestudio.model.StyleProject
import kotlinx.coroutines.*

/**
 * Preview engine for step patterns. Uses Android's built-in tone generator as a lightweight
 * metronomic preview. Replaceable by a sample/SoundFont engine in a later audio milestone.
 */
class PatternPlayer {
    private var job: Job? = null
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)

    fun start(project: StyleProject, onStep: (Int) -> Unit) {
        stop()
        val stepMs = (60_000.0 / project.bpm / 4.0).toLong().coerceAtLeast(40)
        job = CoroutineScope(Dispatchers.Default).launch {
            var step = 0
            while (isActive) {
                onStep(step)
                val active = project.tracks.filter { !it.muted && it.steps.getOrElse(step) { 0 } == 1 }
                if (active.isNotEmpty()) {
                    val isKick = active.any { it.id == "kick" }
                    val isSnare = active.any { it.id == "snare" }
                    tone.startTone(
                        when { isKick -> ToneGenerator.TONE_PROP_BEEP2; isSnare -> ToneGenerator.TONE_PROP_ACK; else -> ToneGenerator.TONE_PROP_BEEP },
                        45
                    )
                }
                delay(stepMs)
                step = (step + 1) % 16
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        tone.stopTone()
    }

    fun release() {
        stop()
        tone.release()
    }
}
