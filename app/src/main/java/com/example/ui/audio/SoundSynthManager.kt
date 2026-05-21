package com.example.ui.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import kotlin.random.Random

class SoundSynthManager(private val context: Context) {
    private var swipeAudioTrack: AudioTrack? = null
    private val sampleRate = 44100
    private val durationMs = 280
    private var isMuted = false

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    init {
        prepareSwipeSound()
    }

    /**
     * Synthesizes and pre-loads a realistic cash sliding sound ("swwssshhhh") in STATIC mode.
     * This ensures zero-latency playback when the user triggers a swipe.
     */
    private fun prepareSwipeSound() {
        Thread {
            try {
                val numSamples = sampleRate * durationMs / 1000
                val audioBuffer = ShortArray(numSamples)
                
                var lastNoise = 0f
                for (i in 0 until numSamples) {
                    val t = i.toFloat() / numSamples
                    
                    // Attack-Sustain-Decay Envelope for cash paper slide
                    val envelope = if (t < 0.12f) {
                        // Quick linear-quadratic attack
                        val progress = t / 0.12f
                        progress * progress
                    } else if (t < 0.35f) {
                        // Soft sustain brush
                        1.0f
                    } else {
                        // Smooth cubic decay
                        val progress = (t - 0.35f) / 0.65f
                        val inv = 1.0f - progress
                        inv * inv * inv
                    }

                    // Generate raw white noise
                    val rawNoise = Random.nextFloat() * 2f - 1f
                    
                    // High-pass filter to restrict to paper hiss frequencies (eliminating rumbling basstone)
                    // y[n] = x[n] - 0.92 * x[n-1]
                    val filteredNoise = rawNoise - 0.92f * lastNoise
                    lastNoise = rawNoise

                    // Add a secondary resonance for tactile "paper rub" texturing
                    val textureOscillator = kotlin.math.sin(t * 2.0 * kotlin.math.PI * 450.0) // 450Hz low rub vibration
                    val combinedSignSig = (filteredNoise * 0.85f) + (textureOscillator.toFloat() * 0.15f * Random.nextFloat())

                    // Final scaling and writing to buffer
                    audioBuffer[i] = (combinedSignSig * envelope * 0.22f * Short.MAX_VALUE).toInt().toShort()
                }

                // Create static-mode audio track for minimum latency
                val audioTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    audioBuffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                
                audioTrack.write(audioBuffer, 0, audioBuffer.size)
                swipeAudioTrack = audioTrack
            } catch (e: Exception) {
                Log.e("SoundSynthManager", "Failed to synthesize swipe sound", e)
            }
        }.start()
    }

    /**
     * Plays the custom synthesized swipe sound with zero latency.
     */
    fun playSwipeSound() {
        if (isMuted) return
        try {
            swipeAudioTrack?.let { track ->
                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.stop()
                    track.reloadStaticData()
                    track.play()
                }
            }
        } catch (e: Exception) {
            Log.e("SoundSynthManager", "Error playing swipe sound", e)
        }
    }

    /**
     * Synthesizes and plays a lower-frequency coin sound or cash success chime
     */
    fun playSuccessChime() {
        if (isMuted) return
        Thread {
            try {
                // Play a brief lovely harmonic major chord chime (synthesized tone)
                val rate = 44100
                val duration = 400
                val samples = rate * duration / 1000
                val buffer = ShortArray(samples)

                for (i in 0 until samples) {
                    val t = i.toFloat() / rate
                    val envelope = if (t < 0.05f) t / 0.05f else (1f - (t - 0.05f)/(0.35f))
                    if (envelope < 0) continue

                    // Harmonic chord of notes: Tonic (E5:659.25Hz), Major Third (G#5:830.6Hz), Perfect Fifth (B5:987.77Hz)
                    val tone1 = kotlin.math.sin(2.0 * kotlin.math.PI * 659.25 * t)
                    val tone2 = kotlin.math.sin(2.0 * kotlin.math.PI * 830.6 * t)
                    val tone3 = kotlin.math.sin(2.0 * kotlin.math.PI * 987.77 * t)
                    val sum = (tone1 + tone2 + tone3) / 3.0f

                    buffer[i] = (sum * envelope * 0.3f * Short.MAX_VALUE).toInt().toShort()
                }

                val track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    rate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    buffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(450)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.e("SoundSynthManager", "Error playing success chime", e)
            }
        }.start()
    }

    /**
     * Performs a tactile micro-vibration haptic pulse
     */
    fun triggerHapticFeedback() {
        try {
            vibrator?.let { v ->
                if (v.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        v.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(12)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SoundSynthManager", "Haptic vibrator error", e)
        }
    }

    /**
     * Sound toggling
     */
    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun isSoundMuted(): Boolean = isMuted

    fun release() {
        try {
            swipeAudioTrack?.stop()
            swipeAudioTrack?.release()
        } catch (e: Exception) { /* ignore */ }
    }
}
