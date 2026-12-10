package com.onelinux.s24.ui.expressive

import android.annotation.SuppressLint
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Material 3 Expressive "spring physics": a critically-tunable damped spring integrated on the display frame clock
 * (no extra dependency). [dampingRatio] < 1 gives the bouncy, overshooting feel of Expressive motion.
 */
class SpringFloat(
    private val stiffness: Float = 700f,
    dampingRatio: Float = 0.55f,
    initial: Float = 1f,
    private val onUpdate: (Float) -> Unit,
) : Choreographer.FrameCallback {

    private val damping = 2f * dampingRatio * sqrt(stiffness)
    var value: Float = initial
        private set
    private var velocity = 0f
    private var target = initial
    private var lastNanos = 0L
    private var running = false

    fun animateTo(newTarget: Float) {
        target = newTarget
        if (!running) {
            running = true
            lastNanos = 0L
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun jumpTo(v: Float) {
        cancel()
        value = v
        target = v
        velocity = 0f
        onUpdate(v)
    }

    fun cancel() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (lastNanos == 0L) lastNanos = frameTimeNanos
        val dt = ((frameTimeNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.032f)
        lastNanos = frameTimeNanos
        val steps = 4
        val h = dt / steps
        repeat(steps) {
            val force = -stiffness * (value - target) - damping * velocity
            velocity += force * h
            value += velocity * h
        }
        onUpdate(value)
        if (abs(value - target) < 0.0005f && abs(velocity) < 0.01f) {
            value = target
            velocity = 0f
            onUpdate(value)
            running = false
        } else {
            Choreographer.getInstance().postFrameCallback(this)
        }
    }
}

object Springs {
    /** Press-to-shrink / release-to-overshoot scale feedback; never consumes the touch, so clicks keep working. */
    @SuppressLint("ClickableViewAccessibility")
    fun attachPress(view: View, pressedScale: Float = 0.93f) {
        val spring = SpringFloat(stiffness = 900f, dampingRatio = 0.5f) { s ->
            view.scaleX = s
            view.scaleY = s
        }
        view.setOnTouchListener { _, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> spring.animateTo(pressedScale)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> spring.animateTo(1f)
            }
            false
        }
        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) = spring.cancel()
        })
    }

    /** Springy entrance: scale/alpha from [from] to 1 with overshoot. */
    fun popIn(view: View, from: Float = 0.82f) {
        view.alpha = 0f
        val spring = SpringFloat(stiffness = 420f, dampingRatio = 0.5f, initial = from) { s ->
            view.scaleX = s
            view.scaleY = s
            view.alpha = ((s - from) / (1f - from)).coerceIn(0f, 1f)
        }
        spring.jumpTo(from)
        spring.animateTo(1f)
    }
}
