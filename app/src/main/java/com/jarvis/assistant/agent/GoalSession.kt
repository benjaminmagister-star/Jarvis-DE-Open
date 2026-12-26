package com.jarvis.assistant.agent

import android.os.SystemClock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** A session is created only after an explicit user request. */
class GoalSession(val goal: String) {
    init { require(goal.isNotBlank()) }
    private val stopped = AtomicBoolean(false)
    private val steps = AtomicInteger(0)
    private val deadline = SystemClock.elapsedRealtime() + 120_000L
    fun stop() { stopped.set(true) }
    fun isActive(): Boolean = !stopped.get() && SystemClock.elapsedRealtime() < deadline && steps.get() < 30
    @Synchronized fun beginStep(): Boolean {
        if (!isActive()) return false
        steps.incrementAndGet()
        return true
    }
    fun completed() { stop() }
}
