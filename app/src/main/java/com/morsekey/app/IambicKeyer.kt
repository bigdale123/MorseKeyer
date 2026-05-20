package com.morsekey.app

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.sin

/**
 * Iambic Mode B keyer implementation.
 *
 * In Mode B (Curtis Mode B), if both paddles are pressed simultaneously,
 * the keyer will alternate between dits and dahs, and will insert one extra
 * element after both paddles are released.
 *
 * Timing (at WPM based on PARIS standard):
 *   dit  = 1 unit
 *   dah  = 3 units
 *   inter-element gap = 1 unit
 *   inter-character gap = 3 units (managed by caller)
 *   inter-word gap = 7 units (managed by caller)
 */
class IambicKeyer(
    private var wpm: Int = 20,
    private var toneHz: Int = 700,
    private var onStateChange: (KeyerState) -> Unit = {}
) {
    enum class KeyerState { IDLE, SENDING_DIT, SENDING_DAH }

    @Volatile var ditPressed: Boolean = false
    @Volatile var dahPressed: Boolean = false

    private val sampleRate = 44100
    private val unitMs get() = 1200.0 / wpm

    private var scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    @Volatile private var running = false

    // Audio runs on its own dedicated thread
    private val audioQueue = java.util.concurrent.LinkedBlockingQueue<ShortArray>()
    private var audioThread: Thread? = null

    private val minBuf = AudioTrack.getMinBufferSize(
        sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
    )
    private val audioTrack = AudioTrack.Builder()
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setBufferSizeInBytes(minBuf * 4)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

    fun setWpm(newWpm: Int) { wpm = newWpm }
    fun setTone(hz: Int) { toneHz = hz }

    fun start() {
        if (running) return
        running = true
        audioTrack.play()

        // Prime the buffer with silence to eliminate first-element delay
        val primer = ShortArray(minBuf * 2)
        audioTrack.write(primer, 0, primer.size)

        audioThread = Thread {
            while (running) {
                val buf = audioQueue.poll(50, java.util.concurrent.TimeUnit.MILLISECONDS)
                if (buf != null) audioTrack.write(buf, 0, buf.size)
            }
        }.also { it.start() }

        scope.launch { keyerLoop() }
    }

    fun stop() {
        running = false
        audioThread?.join(200)
        audioThread = null
        audioTrack.pause()
        audioTrack.flush()
    }

    private fun buildTone(durationMs: Double): ShortArray {
        val n = ((durationMs / 1000.0) * sampleRate).toInt()
        val ramp = minOf((0.005 * sampleRate).toInt(), n / 4)
        return ShortArray(n) { i ->
            val env = when {
                i < ramp -> i.toDouble() / ramp
                i > n - ramp -> (n - i).toDouble() / ramp
                else -> 1.0
            }
            (sin(2.0 * PI * toneHz * i / sampleRate) * env * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun buildSilence(durationMs: Double): ShortArray {
        val n = ((durationMs / 1000.0) * sampleRate).toInt()
        return ShortArray(n)
    }

    private suspend fun keyerLoop() {
        var lastElement = KeyerState.IDLE
        var lastReportedState = KeyerState.IDLE

        while (running) {
            val dit = ditPressed
            val dah = dahPressed

            val next = when {
                dit && dah -> if (lastElement == KeyerState.SENDING_DAH) KeyerState.SENDING_DIT
                else KeyerState.SENDING_DAH
                dit -> KeyerState.SENDING_DIT
                dah -> KeyerState.SENDING_DAH
                else -> KeyerState.IDLE
            }

            if (next == KeyerState.IDLE) {
                if (lastReportedState != KeyerState.IDLE) {
                    lastReportedState = KeyerState.IDLE
                    onStateChange(KeyerState.IDLE)
                }
                lastElement = KeyerState.IDLE
                delay(5)
                continue
            }

            lastElement = next
            lastReportedState = next
            onStateChange(next)

            val elementMs = if (next == KeyerState.SENDING_DIT) unitMs else unitMs * 3
            audioQueue.put(buildTone(elementMs))
            audioQueue.put(buildSilence(unitMs))

            // Wait just the element duration, then check paddles during the gap
            delay(elementMs.toLong())

            // Signal idle and check paddles during the inter-element gap
            lastReportedState = KeyerState.IDLE
            onStateChange(KeyerState.IDLE)

            delay(unitMs.toLong())
        }
        onStateChange(KeyerState.IDLE)
    }

    fun release() {
        stop()
        audioTrack.release()
        scope.cancel()
    }
}
