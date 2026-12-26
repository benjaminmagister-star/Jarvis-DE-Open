package com.jarvis.assistant.voice

import android.content.Context
import java.util.concurrent.atomic.AtomicBoolean

/** UI must stop the regular microphone listener and obtain consent before starting. */
class OwnerVoiceEnrollment(private val context: Context) {
    private val cancelled = AtomicBoolean(false)
    private val running = AtomicBoolean(false)
    private val samples = mutableListOf<FloatArray>()
    val prompts = listOf(
        "Hallo Jarvis, ich möchte meine Stimme anlernen.",
        "Öffne bitte meine Musik und gehe anschließend zurück.",
        "Heute benutze ich meinen persönlichen Sprachassistenten."
    )
    @Synchronized fun sampleCount(): Int = samples.size
    fun cancel() { cancelled.set(true) }
    @Synchronized fun reset() {
        check(!running.get())
        samples.forEach { it.fill(0f) }
        samples.clear()
        cancelled.set(false)
    }
    fun capture(): Boolean {
        if (!running.compareAndSet(false, true)) return false
        try {
            if (cancelled.get() || sampleCount() >= prompts.size) return false
            val sample = OwnerVoiceRecorder.recordSample { cancelled.get() } ?: return false
            synchronized(this) {
                if (cancelled.get()) { sample.fill(0f); return false }
                samples.add(sample)
            }
            return true
        } finally { running.set(false) }
    }
    @Synchronized fun finish(): Boolean {
        if (running.get() || cancelled.get() || samples.size != prompts.size) return false
        return try {
            val model = OwnerVoiceRecorder.prepareModel(context)
            if (cancelled.get()) false else OwnerVoiceProfile(context, model).enroll(samples)
        } finally {
            samples.forEach { it.fill(0f) }
            samples.clear()
        }
    }
}
