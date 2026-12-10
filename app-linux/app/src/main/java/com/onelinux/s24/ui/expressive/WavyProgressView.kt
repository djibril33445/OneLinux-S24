package com.onelinux.s24.ui.expressive

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.widget.ProgressBar
import com.onelinux.s24.R
import kotlin.math.PI
import kotlin.math.sin

/**
 * Material 3 Expressive wavy progress indicator (emerald #2FBF66 wave, sage track, round caps).
 * Drop-in replacement for a horizontal [ProgressBar]: keeps `progress`, `max` and `isIndeterminate`
 * and only replaces the drawing (the wave keeps travelling even for determinate progress).
 */
class WavyProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ProgressBar(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val strokePx = 6f * density
    private val amplitudePx = 3f * density
    private val wavelengthPx = 30f * density
    private val gapPx = 6f * density

    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = strokePx
        color = context.getColor(R.color.ol_primary)
    }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = strokePx
        color = context.getColor(R.color.ol_wave_track)
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = context.getColor(R.color.ol_primary)
    }
    private val path = Path()
    private var startNanos = System.nanoTime()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = (2 * amplitudePx + strokePx + 4f * density).toInt()
        setMeasuredDimension(getDefaultSize(suggestedMinimumWidth, widthMeasureSpec), resolveSize(h, heightMeasureSpec))
    }

    @Synchronized
    override fun onDraw(canvas: Canvas) {
        val left = paddingLeft + strokePx / 2f
        val right = width - paddingRight - strokePx / 2f
        val cy = height / 2f
        if (right <= left) return
        val total = right - left
        val t = (System.nanoTime() - startNanos) / 1_000_000_000f
        val phase = (t * 1.3f) * (2f * PI.toFloat())       // wave travels ~0.2 wavelength/s per radian step

        val activeStart: Float
        val activeEnd: Float
        if (isIndeterminate) {
            // Sliding segment (40 % of the track) with eased head/tail, like the M3 indeterminate indicator.
            val cycle = (t % 1.8f) / 1.8f
            val eased = cycle * cycle * (3f - 2f * cycle)
            val seg = total * 0.4f
            val head = -seg + eased * (total + seg)
            activeStart = (left + head).coerceIn(left, right)
            activeEnd = (left + head + seg).coerceIn(left, right)
        } else {
            val maxV = max.coerceAtLeast(1)
            val frac = (progress.toFloat() / maxV).coerceIn(0f, 1f)
            activeStart = left
            activeEnd = left + total * frac
        }

        // Track (straight, sage) on both sides of the active wave, separated by a small gap.
        if (activeStart - left > gapPx) canvas.drawLine(left, cy, activeStart - gapPx, cy, trackPaint)
        if (right - activeEnd > gapPx) canvas.drawLine(activeEnd + gapPx, cy, right, cy, trackPaint)
        if (!isIndeterminate) canvas.drawCircle(right, cy, strokePx * 0.35f, dotPaint)

        // Wavy active segment.
        if (activeEnd - activeStart > 0.5f) {
            path.reset()
            var x = activeStart
            val step = 3f * density
            val k = (2f * PI.toFloat()) / wavelengthPx
            val ramp = 10f * density      // amplitude eases in/out at the ends so the caps stay round
            path.moveTo(x, cy)
            while (x < activeEnd) {
                val edge = minOf(x - activeStart, activeEnd - x)
                val a = amplitudePx * (edge / ramp).coerceIn(0f, 1f)
                path.lineTo(x, cy + a * sin(k * (x - left) - phase))
                x += step
            }
            path.lineTo(activeEnd, cy)
            canvas.drawPath(path, wavePaint)
        } else if (!isIndeterminate) {
            canvas.drawCircle(left, cy, strokePx / 2f, dotPaint)
        }
        postInvalidateOnAnimation()
    }
}
