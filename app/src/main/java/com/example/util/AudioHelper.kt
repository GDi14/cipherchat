package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.audiofx.Visualizer
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.io.File
import java.io.IOException

class AudioRecorderHelper(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMillis: Long = 0L
    private var visualizer: Visualizer? = null
    @Volatile private var frequencyLevels = floatArrayOf(0f, 0f, 0f)
    @Volatile private var hasFrequencyCapture = false
    var isRecording: Boolean = false
        private set

    fun startRecording(): Boolean {
        return try {
            val audioDir = File(context.cacheDir, "audio_recordings").apply { mkdirs() }
            val file = File(audioDir, "voice_${System.currentTimeMillis()}.m4a")
            currentFile = file

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            // MediaRecorder does not expose audioSessionId, so we pass 0 for global mix.
            // This may fail depending on permissions (requires MODIFY_AUDIO_SETTINGS),
            // but startSpectrumCapture will catch the exception and fall back to amplitude.
            startSpectrumCapture(0)
            startTimeMillis = System.currentTimeMillis()
            isRecording = true
            true
        } catch (e: Exception) {
            e.printStackTrace()
            isRecording = false
            cleanup()
            false
        }
    }

    fun stopRecording(): Pair<File, Int>? {
        if (!isRecording || mediaRecorder == null) return null
        return try {
            stopSpectrumCapture()
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
            val durationSec = ((System.currentTimeMillis() - startTimeMillis) / 1000).toInt().coerceAtLeast(1)
            val file = currentFile
            if (file != null && file.exists() && file.length() > 0) {
                Pair(file, durationSec)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cleanup()
            null
        }
    }

    fun cancelRecording() {
        cleanup()
    }

    /** Peak PCM amplitude since the previous poll (0..32767 on Android). */
    fun getNormalizedAmplitude(): Float {
        if (!isRecording) return 0f
        return try {
            ((mediaRecorder?.maxAmplitude ?: 0) / 8000f).coerceIn(0f, 1f)
        } catch (_: RuntimeException) {
            0f
        }
    }

    fun getFrequencyLevels(): List<Float> =
        if (hasFrequencyCapture) frequencyLevels.toList() else emptyList()

    private fun startSpectrumCapture(audioSessionId: Int) {
        stopSpectrumCapture()
        try {
            val size = Visualizer.getCaptureSizeRange().let { (minSize, maxSize) ->
                Integer.highestOneBit(maxSize).coerceAtLeast(minSize)
            }
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = size
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(v: Visualizer, data: ByteArray, samplingRate: Int) = Unit

                    override fun onFftDataCapture(v: Visualizer, data: ByteArray, samplingRate: Int) {
                        frequencyLevels = extractFrequencyLevels(data, samplingRate)
                        hasFrequencyCapture = true
                    }
                }, (Visualizer.getMaxCaptureRate() / 2).coerceAtLeast(1), false, true)
                enabled = true
            }
        } catch (_: Exception) {
            // Some devices do not expose a Visualizer for MediaRecorder.
            // Amplitude-driven motion remains available as a fallback.
            visualizer = null
        }
    }

    private fun stopSpectrumCapture() {
        try {
            visualizer?.enabled = false
            visualizer?.release()
        } catch (_: Exception) { }
        visualizer = null
        frequencyLevels = floatArrayOf(0f, 0f, 0f)
        hasFrequencyCapture = false
    }

    private fun extractFrequencyLevels(fft: ByteArray, samplingRateMilliHz: Int): FloatArray {
        val sampleRate = samplingRateMilliHz / 1000f
        // FFT data packs real/imaginary bytes for each bin, so there are
        // fft.size / 2 frequency bins in the captured byte array.
        val binHz = sampleRate / (fft.size / 2f)
        val bands = arrayOf(40f..250f, 250f..2000f, 2000f..8000f)
        return FloatArray(3) { bandIndex ->
            val range = bands[bandIndex]
            val firstBin = maxOf(1, (range.start / binHz).toInt())
            val lastBin = minOf(fft.size / 2 - 1, (range.endInclusive / binHz).toInt())
            var power = 0.0
            var count = 0
            for (bin in firstBin..lastBin) {
                val real = fft[2 * bin].toInt()
                val imaginary = fft[2 * bin + 1].toInt()
                power += real * real + imaginary * imaginary
                count++
            }
            val rms = if (count > 0) kotlin.math.sqrt(power / count).toFloat() else 0f
            // Map FFT byte energy to a useful 0..1 envelope before VoiceBeam gain.
            (rms / 45f).coerceIn(0f, 1f)
        }
    }

    private fun cleanup() {
        stopSpectrumCapture()
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {}
        mediaRecorder = null
        isRecording = false
        currentFile?.delete()
        currentFile = null
    }
}

class AudioPlayerHelper {
    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingPath: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null

    fun isPlaying(path: String): Boolean {
        return mediaPlayer?.isPlaying == true && currentPlayingPath == path
    }

    fun play(
        path: String,
        onProgress: (progressFloat: Float, currentSec: Int) -> Unit,
        onCompletion: () -> Unit
    ) {
        stop()
        try {
            val player = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
            }
            mediaPlayer = player
            currentPlayingPath = path

            val totalDuration = player.duration.coerceAtLeast(1)

            val runnable = object : Runnable {
                override fun run() {
                    val p = mediaPlayer
                    if (p != null && p.isPlaying) {
                        val currentPos = p.currentPosition
                        val fraction = (currentPos.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
                        val sec = currentPos / 1000
                        onProgress(fraction, sec)
                        handler.postDelayed(this, 100)
                    }
                }
            }
            progressRunnable = runnable
            handler.post(runnable)

            player.setOnCompletionListener {
                stop()
                onCompletion()
            }
        } catch (e: IOException) {
            e.printStackTrace()
            stop()
            onCompletion()
        }
    }

    fun pause() {
        mediaPlayer?.pause()
        progressRunnable?.let { handler.removeCallbacks(it) }
    }

    fun stop() {
        progressRunnable?.let { handler.removeCallbacks(it) }
        progressRunnable = null
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {}
        mediaPlayer = null
        currentPlayingPath = null
    }
}
