package com.jarvis.assistant.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
import kotlin.math.sin

/**
 * Status orb: a segmented HUD reactor that breathes when ready, sends out rings while listening and has a
 * thin spinning arc while working.
 */
class ArcReactorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    enum class Mode { OFF, IDLE, LISTENING, WORKING }

    var mode: Mode = Mode.OFF
        set(value) { field = value; invalidate() }

    /** Disable for screenshots/tests so a single static frame is drawn. */
    var animate = true

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val arc = RectF()
    private val startTime = System.currentTimeMillis()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val t = if (animate) (System.currentTimeMillis() - startTime) / 1000f else 0.4f
        val cx = width / 2f
        val cy = height / 2f
        val r = min(width, height) / 2f
        val core = r * 0.5f

        val color = when (mode) {
            Mode.OFF -> Color.rgb(53, 89, 110)
            Mode.WORKING -> Color.rgb(255, 190, 90)
            else -> Color.rgb(86, 223, 255)
        }

        // HUD rings and rotating segmented instrumentation.
        ring.strokeWidth = r * 0.012f
        ring.color = withAlpha(color, 90)
        canvas.drawCircle(cx, cy, r * 0.94f, ring)
        canvas.drawCircle(cx, cy, r * 0.72f, ring)
        val outer = r * 0.85f
        arc.set(cx - outer, cy - outer, cx + outer, cy + outer)
        ring.strokeWidth = r * 0.035f
        ring.color = withAlpha(color, 180)
        val rotation = if (mode == Mode.OFF) 0f else t * 24f
        for (i in 0 until 12) {
            canvas.drawArc(arc, i * 30f + rotation, 19f, false, ring)
        }
        ring.strokeWidth = r * 0.018f
        for (i in 0 until 60) {
            val a = i * Math.PI / 30.0
            val inner = r * if (i % 5 == 0) 0.75f else 0.78f
            canvas.drawLine(cx + (kotlin.math.cos(a) * inner).toFloat(),
                cy + (kotlin.math.sin(a) * inner).toFloat(),
                cx + (kotlin.math.cos(a) * r * 0.81f).toFloat(),
                cy + (kotlin.math.sin(a) * r * 0.81f).toFloat(), ring)
        }

        when (mode) {
            Mode.LISTENING -> {
                // Two rings expanding outwards and fading.
                ring.strokeWidth = r * 0.02f
                for (i in 0 until 2) {
                    val p = ((t * 0.8f + i * 0.5f) % 1f)
                    ring.color = withAlpha(color, (110 * (1 - p)).toInt())
                    canvas.drawCircle(cx, cy, core + (r * 0.95f - core) * p, ring)
                }
            }
            Mode.WORKING -> {
                ring.strokeWidth = r * 0.03f
                ring.color = withAlpha(color, 40)
                val ar = core + r * 0.18f
                canvas.drawCircle(cx, cy, ar, ring)
                ring.color = color
                arc.set(cx - ar, cy - ar, cx + ar, cy + ar)
                canvas.drawArc(arc, t * 240f, 80f, false, ring)
            }
            else -> {}
        }

        val breathe = if (mode == Mode.IDLE) 1f + 0.03f * sin(t * 1.6f) else 1f
        if (r > 0f) {
            fill.shader = RadialGradient(cx, cy, core * breathe,
                intArrayOf(withAlpha(color, 245), withAlpha(color, 90), withAlpha(color, 0)),
                floatArrayOf(0f, 0.48f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, core * breathe, fill)
            fill.shader = null
        }
        ring.color = color
        ring.strokeWidth = r * 0.025f
        canvas.drawCircle(cx, cy, core * 0.78f * breathe, ring)
        canvas.drawCircle(cx, cy, core * 0.35f * breathe, ring)

        if (animate && mode != Mode.OFF && isAttachedToWindow) postInvalidateOnAnimation()
    }

    private fun withAlpha(c: Int, a: Int) = Color.argb(a.coerceIn(0, 255), Color.red(c), Color.green(c), Color.blue(c))
}
