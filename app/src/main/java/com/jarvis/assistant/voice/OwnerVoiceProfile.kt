package com.jarvis.assistant.voice

import android.content.Context
import com.k2fsa.sherpa.onnx.SpeakerEmbeddingExtractor
import com.k2fsa.sherpa.onnx.SpeakerEmbeddingExtractorConfig
import java.io.File
import kotlin.math.sqrt

/** Local-only speaker profile. Caller must obtain explicit enrollment consent.
 * Experimental similarity threshold; requires calibration before command gating.
 */
class OwnerVoiceProfile(context: Context, private val model: File) {
    private val prefs = context.getSharedPreferences("owner_voice_local", Context.MODE_PRIVATE)

    @Synchronized
    fun embedding(samples: FloatArray): FloatArray? {
        if (!model.isFile || samples.size < 32000 || samples.size > 480000 ||
            samples.any { !it.isFinite() }) return null
        return runCatching {
            val extractor = SpeakerEmbeddingExtractor(config = SpeakerEmbeddingExtractorConfig(model = model.absolutePath))
            try {
                val stream = extractor.createStream()
                try {
                    stream.acceptWaveform(sampleRate = 16000, samples = samples)
                    stream.inputFinished()
                    if (extractor.isReady(stream)) extractor.compute(stream) else null
                } finally { stream.release() }
            } finally { extractor.release() }
        }.getOrNull()
    }

    private fun normalized(v: FloatArray): FloatArray? {
        if (v.isEmpty() || v.any { !it.isFinite() }) return null
        val norm = sqrt(v.sumOf { it.toDouble() * it })
        if (norm < 1e-8) return null
        return FloatArray(v.size) { (v[it] / norm).toFloat() }
    }

    @Synchronized
    fun enroll(examples: List<FloatArray>): Boolean {
        if (examples.size !in 3..8) return false
        val vectors = examples.map { normalized(embedding(it) ?: return false) ?: return false }
        val dim = vectors.first().size
        if (vectors.any { it.size != dim }) return false
        val mean = normalized(FloatArray(dim) { i -> vectors.map { it[i] }.average().toFloat() }) ?: return false
        return prefs.edit().putString("profile", mean.joinToString(",")).commit()
    }

    @Synchronized
    fun similarity(samples: FloatArray): Float? {
        val stored = prefs.getString("profile", null) ?: return null
        val reference = normalized(stored.split(",").map { it.toFloatOrNull() ?: return null }.toFloatArray()) ?: return null
        val candidate = normalized(embedding(samples) ?: return null) ?: return null
        if (reference.size != candidate.size) return null
        return reference.indices.sumOf { reference[it].toDouble() * candidate[it] }.toFloat()
    }

    @Synchronized
    fun clear() { prefs.edit().remove("profile").apply() }
}
