package com.jarvis.assistant.voice

import android.annotation.SuppressLint
import android.media.AudioRecord
import android.media.AudioFormat
import android.media.MediaRecorder
import android.media.audiofx.NoiseSuppressor
import android.content.Context
import java.io.File
import java.security.MessageDigest

object OwnerVoiceRecorder {
    @Synchronized
    fun prepareModel(context: Context): File {
        val target = File(context.noBackupFilesDir, "owner_voice_model.onnx")
        val expected = "98daf9bcf1c8abf3db374fec4c27a5eda7c58705bb3f180d057b085a72a88bb5"
        fun valid(f: File): Boolean {
            if (!f.isFile) return false
            val md = MessageDigest.getInstance("SHA-256")
            f.inputStream().use { input ->
                val buf = ByteArray(65536)
                while (true) { val n = input.read(buf); if (n < 0) break; md.update(buf, 0, n) }
            }
            return md.digest().joinToString("") { "%02x".format(it.toInt() and 255) } == expected
        }
        if (valid(target)) return target
        val tmp = File(context.noBackupFilesDir, "owner_voice_model.part")
        try {
            context.assets.open("owner_voice/model.onnx").use { input -> tmp.outputStream().use { input.copyTo(it) } }
            check(valid(tmp)) { "Stimmenmodell beschädigt." }
            check(tmp.renameTo(target)) { "Stimmenmodell konnte nicht gespeichert werden." }
            return target
        } finally { tmp.delete() }
    }

    /** Call on worker thread after explicit consent, with other microphone listeners stopped. */
    @SuppressLint("MissingPermission")
    fun recordSample(cancelled: () -> Boolean): FloatArray? {
        val rate = 16000
        val min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (min <= 0 || cancelled()) return null
        return runCatching {
            val rec = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, rate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(min, 6400))
            var ns: NoiseSuppressor? = null
            try {
                if (rec.state != AudioRecord.STATE_INITIALIZED) return null
                ns = runCatching { if (NoiseSuppressor.isAvailable()) NoiseSuppressor.create(rec.audioSessionId)?.apply { enabled = true } else null }.getOrNull()
                rec.startRecording()
                val out = FloatArray(rate * 4)
                val buf = ShortArray(1600)
                var pos = 0
                val deadline = android.os.SystemClock.elapsedRealtime() + 7000
                while (pos < out.size && !cancelled() && android.os.SystemClock.elapsedRealtime() < deadline) {
                    val n = rec.read(buf, 0, minOf(buf.size, out.size - pos), AudioRecord.READ_NON_BLOCKING)
                    if (n < 0) return null
                    if (n == 0) { Thread.sleep(10); continue }
                    repeat(n) { out[pos++] = buf[it] / 32768f }
                }
                if (cancelled() || pos != out.size || out.count { kotlin.math.abs(it) > 0.015f } < 3200) null else out
            } finally {
                runCatching { rec.stop() }
                runCatching { ns?.release() }
                rec.release()
            }
        }.getOrNull()
    }
}
