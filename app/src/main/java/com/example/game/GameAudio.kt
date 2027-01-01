package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural audio engine using Android AudioTrack (zero external files).
 * Generates subtle forest wind ambience, footsteps, radio static, water faucet,
 * phone message chime, jumpscare stinger, and dialogue blips.
 */
class GameAudio {
    private val sampleRate = 22050

    @Volatile
    private var running = false

    @Volatile
    private var ambientPaused = true

    @Volatile
    private var engineMode = false

    @Volatile
    private var calmMusicMode = false

    @Volatile
    private var masterVol = 0.8f

    @Volatile
    private var sfxVol = 0.85f

    @Volatile
    private var ambientVol = 0.65f

    private var ambientThread: Thread? = null

    fun setEngineMode(active: Boolean) {
        engineMode = active
    }

    fun setCalmMusicMode(active: Boolean) {
        calmMusicMode = active
    }

    fun startAmbientLoop() {
        if (running) {
            ambientPaused = false
            return
        }
        running = true
        ambientPaused = false
        ambientThread = thread(isDaemon = true, name = "ironbark-ambient") {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@thread

            val chunk = ShortArray(1024)
            var lp1 = 0f
            var lp2 = 0f
            var phase = 0.0
            var enginePhase = 0.0
            val rng = Random(42)
            runCatching { track.play() }

            try {
                while (running) {
                    if (ambientPaused || masterVol <= 0.01f || ambientVol <= 0.01f) {
                        Thread.sleep(60)
                        continue
                    }
                    val gain = masterVol * ambientVol * 0.22f
                    for (i in chunk.indices) {
                        val white = rng.nextFloat() * 2f - 1f
                        lp1 += (white - lp1) * 0.025f
                        lp2 += (lp1 - lp2) * 0.045f
                        phase += 0.00018
                        val gust = 0.55f + 0.45f * sin(phase).toFloat()
                        val sampleFloat = if (calmMusicMode) {
                            // Soft warm ambient chord pad (C-G-A-F calm ending progression)
                            val beat = (phase * 18.0).toInt()
                            val notes = doubleArrayOf(261.63, 329.63, 392.00, 440.00, 349.23, 392.00, 293.66, 329.63)
                            val baseF = notes[beat % notes.size]
                            val fifthF = baseF * 1.5
                            val subF = baseF * 0.5
                            enginePhase += (2.0 * PI * baseF) / sampleRate
                            val tone = (sin(enginePhase) * 0.40 +
                                sin(enginePhase * 1.5) * 0.18 +
                                sin(enginePhase * 0.5) * 0.22).toFloat()
                            val env = (0.65f + 0.35f * sin(phase * 14.0).toFloat())
                            (tone * env + lp2 * 0.08f) * (gain * 1.35f)
                        } else if (engineMode) {
                            enginePhase += (2.0 * PI * 54.0) / sampleRate
                            val hum = (sin(enginePhase) * 0.45 + sin(enginePhase * 2.0) * 0.18).toFloat()
                            (hum + lp2 * 0.35f) * gain
                        } else {
                            lp2 * gust * gain
                        }
                        chunk[i] = (sampleFloat * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun setAmbientPaused(paused: Boolean) {
        ambientPaused = paused
    }

    fun updateVolumes(master: Float, sfx: Float, ambient: Float) {
        masterVol = master.coerceIn(0f, 1f)
        sfxVol = sfx.coerceIn(0f, 1f)
        ambientVol = ambient.coerceIn(0f, 1f)
    }

    fun playFootstep(stealth: Boolean) {
        val amp = (if (stealth) 0.14f else 0.26f) * masterVol * sfxVol
        if (amp <= 0.01f) return
        val baseFreq = if (stealth) 95f else 118f + Random.nextFloat() * 18f
        playBurst(durationMs = 55) { t, progress ->
            val env = (1f - progress) * (1f - progress)
            val thump = sin(2.0 * PI * baseFreq * t).toFloat()
            val wood = (Random.nextFloat() * 2f - 1f) * 0.25f
            (thump * 0.75f + wood) * env * amp
        }
    }

    fun playTypeBlip(speaker: Speaker) {
        val amp = 0.11f * masterVol * sfxVol
        if (amp <= 0.01f) return
        val freq = when (speaker) {
            Speaker.JACK -> 360f + Random.nextFloat() * 40f
            Speaker.CONNOR -> 270f + Random.nextFloat() * 55f
            Speaker.MOM -> 490f + Random.nextFloat() * 35f
            Speaker.WAITRESS -> 445f + Random.nextFloat() * 40f
            Speaker.CHIEF -> 185f + Random.nextFloat() * 25f
            Speaker.MITCH -> 255f + Random.nextFloat() * 35f
            Speaker.KAYLA -> 515f + Random.nextFloat() * 40f
            Speaker.SILAS -> 200f + Random.nextFloat() * 18f
            Speaker.NARRATOR -> 500f
        }
        playBurst(durationMs = 24) { t, progress ->
            val env = (1f - progress)
            val wave = if (speaker == Speaker.CONNOR) {
                sin(2.0 * PI * freq * t).toFloat() * 0.7f + (Random.nextFloat() * 2f - 1f) * 0.2f
            } else {
                sin(2.0 * PI * freq * t).toFloat()
            }
            wave * env * amp
        }
    }

    fun playRadioSquelch() {
        val amp = 0.22f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 140) { t, progress ->
            val env = if (progress < 0.75f) 1f else (1f - (progress - 0.75f) / 0.25f)
            val hiss = (Random.nextFloat() * 2f - 1f) * 0.55f
            val chirp = if (progress > 0.72f) sin(2.0 * PI * 1450.0 * t).toFloat() * 0.25f else 0f
            (hiss + chirp) * env * amp
        }
    }

    fun playPhoneChime() {
        val amp = 0.22f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 160) { t, progress ->
            val f = if (progress < 0.5f) 880.0 else 1175.0
            val env = (1f - progress * 0.7f)
            sin(2.0 * PI * f * t).toFloat() * env * amp
        }
    }

    fun playWaterFlow() {
        val amp = 0.20f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 420) { _, progress ->
            val env = sin(progress * PI).toFloat()
            val hiss = (Random.nextFloat() * 2f - 1f) * 0.55f
            hiss * env * amp
        }
    }

    fun playCashRegister() {
        val amp = 0.24f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 200) { t, progress ->
            val f = if (progress < 0.35f) 1320.0 else 1760.0
            val env = (1f - progress) * (1f - progress * 0.4f)
            sin(2.0 * PI * f * t).toFloat() * env * amp
        }
    }

    fun playScareStinger() {
        val amp = 0.42f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 360) { t, progress ->
            val env = (1f - progress) * (1f - progress * 0.3f)
            val low = sin(2.0 * PI * 72.0 * t).toFloat() * 0.6f
            val shriek = sin(2.0 * PI * 540.0 * t).toFloat() * 0.35f
            val dissonant = sin(2.0 * PI * 578.0 * t).toFloat() * 0.35f
            val burst = (Random.nextFloat() * 2f - 1f) * (1f - progress) * 0.4f
            (low + shriek + dissonant + burst).coerceIn(-1f, 1f) * env * amp
        }
    }

    fun playTruckWhoosh() {
        val amp = 0.34f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 680) { t, progress ->
            val env = sin(progress * PI).toFloat()
            val dopplerFreq = 125.0 - 65.0 * progress
            val rumble = sin(2.0 * PI * dopplerFreq * t).toFloat() * 0.55f
            val wind = (Random.nextFloat() * 2f - 1f) * 0.55f
            (rumble + wind) * env * amp
        }
    }

    fun playSwitchClick() {
        val amp = 0.30f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 45) { t, progress ->
            val env = (1f - progress) * (1f - progress) * (1f - progress)
            val click = sin(2.0 * PI * 980.0 * t).toFloat() * 0.6f + (Random.nextFloat() * 2f - 1f) * 0.4f
            click * env * amp
        }
    }

    fun playInteractConfirm() {
        val amp = 0.20f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 95) { t, progress ->
            val freq = if (progress < 0.45f) 440.0 else 660.0
            val env = (1f - progress * 0.85f)
            sin(2.0 * PI * freq * t).toFloat() * env * amp
        }
    }

    fun playCoffeeOrStove() {
        val amp = 0.20f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 190) { _, progress ->
            val env = sin(progress * PI).toFloat()
            val crackle = (Random.nextFloat() * 2f - 1f) * 0.5f
            crackle * env * amp
        }
    }

    fun playDoorKnock() {
        val amp = 0.36f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 680) { t, progress ->
            // Three distinct low-mid woody knocks at t=0.04, 0.25, 0.46
            val peaks = listOf(0.05f, 0.35f, 0.65f)
            var out = 0f
            for (p in peaks) {
                val d = progress - p
                if (d in 0f..0.11f) {
                    val env = (1f - d / 0.11f)
                    val thud = sin(2.0 * PI * 145.0 * t).toFloat() * 0.72f +
                        sin(2.0 * PI * 310.0 * t).toFloat() * 0.28f
                    out += thud * env * env
                }
            }
            out * amp
        }
    }

    fun playMicrowaveDing() {
        val amp = 0.28f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 520) { t, progress ->
            val env = (1f - progress) * (1f - progress)
            val bell = sin(2.0 * PI * 1568.0 * t).toFloat() * 0.65f +
                sin(2.0 * PI * 3136.0 * t).toFloat() * 0.35f
            bell * env * amp
        }
    }

    fun playCameraShutter() {
        val amp = 0.38f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 210) { t, progress ->
            val click1 = if (progress < 0.14f) (Random.nextFloat() * 2f - 1f) * (1f - progress / 0.14f) else 0f
            val click2 = if (progress in 0.24f..0.42f) {
                val p = (progress - 0.24f) / 0.18f
                sin(2.0 * PI * 1200.0 * t).toFloat() * (1f - p) * 0.6f + (Random.nextFloat() * 2f - 1f) * (1f - p) * 0.4f
            } else 0f
            val flashWhine = if (progress > 0.35f) {
                sin(2.0 * PI * 2400.0 * t).toFloat() * ((progress - 0.35f) * 0.16f)
            } else 0f
            (click1 + click2 + flashWhine).coerceIn(-1f, 1f) * amp
        }
    }

    fun playEngineStart() {
        val amp = 0.34f * masterVol * sfxVol
        if (amp <= 0.01f) return
        playBurst(durationMs = 760) { t, progress ->
            val f = if (progress < 0.45f) 42.0 + 38.0 * sin(progress * 28.0) else 66.0 + 28.0 * (progress - 0.45f)
            val rumble = sin(2.0 * PI * f * t).toFloat() * 0.65f + sin(2.0 * PI * f * 2.0 * t).toFloat() * 0.22f
            val gravel = (Random.nextFloat() * 2f - 1f) * 0.25f * (1f - progress * 0.5f)
            val env = sin((progress * PI).coerceIn(0.0, PI)).toFloat().coerceAtLeast(0.2f)
            (rumble + gravel) * env * amp
        }
    }

    private fun playBurst(durationMs: Int, generator: (t: Double, progress: Float) -> Float) {
        thread(isDaemon = true) {
            val count = (sampleRate * durationMs / 1000).coerceAtLeast(128)
            val buf = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val p = i.toFloat() / count
                buf[i] = (generator(t, p) * 32767f).toInt().coerceIn(-32768, 32767).toShort()
            }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@thread

            runCatching {
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 45L)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        running = false
        ambientPaused = true
        ambientThread = null
    }
}
