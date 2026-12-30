package game.all.patternlock.audio

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundManager {

    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 90)
        } catch (_: Exception) {}
    }

    /**
     * Distinct pitch tone for each dot (0 to 8).
     */
    fun playDotBeep(dotIndex: Int) {
        val toneType = when (dotIndex % 9) {
            0 -> ToneGenerator.TONE_DTMF_1
            1 -> ToneGenerator.TONE_DTMF_2
            2 -> ToneGenerator.TONE_DTMF_3
            3 -> ToneGenerator.TONE_DTMF_4
            4 -> ToneGenerator.TONE_DTMF_5
            5 -> ToneGenerator.TONE_DTMF_6
            6 -> ToneGenerator.TONE_DTMF_7
            7 -> ToneGenerator.TONE_DTMF_8
            else -> ToneGenerator.TONE_DTMF_9
        }
        playTone(toneType, 80)
    }

    /**
     * Futuristic synth blip for pattern preview generation.
     */
    fun playPreviewBeep(step: Int) {
        val toneType = when (step % 5) {
            0 -> ToneGenerator.TONE_PROP_BEEP
            1 -> ToneGenerator.TONE_DTMF_A
            2 -> ToneGenerator.TONE_DTMF_B
            3 -> ToneGenerator.TONE_DTMF_C
            else -> ToneGenerator.TONE_DTMF_D
        }
        playTone(toneType, 90)
    }

    /**
     * Cheerful double chime for correct pattern!
     */
    fun playSuccessSound() {
        CoroutineScope(Dispatchers.Default).launch {
            playTone(ToneGenerator.TONE_PROP_ACK, 120)
            delay(100L)
            playTone(ToneGenerator.TONE_DTMF_D, 140)
        }
    }

    /**
     * Low buzz error sound for wrong pattern.
     */
    fun playErrorSound() {
        CoroutineScope(Dispatchers.Default).launch {
            playTone(ToneGenerator.TONE_PROP_NACK, 150)
            delay(120L)
            playTone(ToneGenerator.TONE_SUP_ERROR, 200)
        }
    }

    /**
     * Fanfare victory chime sequence for match winner!
     */
    fun playVictorySound() {
        CoroutineScope(Dispatchers.Default).launch {
            val tones = listOf(
                ToneGenerator.TONE_DTMF_1 to 100L,
                ToneGenerator.TONE_DTMF_3 to 100L,
                ToneGenerator.TONE_DTMF_5 to 100L,
                ToneGenerator.TONE_DTMF_D to 300L
            )
            for ((tone, duration) in tones) {
                playTone(tone, duration.toInt())
                delay(duration + 40L)
            }
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(toneType, durationMs)
        } catch (_: Exception) {}
    }
}
