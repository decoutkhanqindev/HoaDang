package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.sqrt

class DampedOscillator(
    private val stiffness: Float,
    dampingRatio: Float,
    private val restThreshold: Float = DEFAULT_REST_THRESHOLD,
) {
    private val omega = sqrt(stiffness)
    private val damping = 2f * dampingRatio * omega
    private val clock = FixedStepClock()

    var value: Float = 0f
        private set
    var velocity: Float = 0f
        private set
    var isAtRest: Boolean by mutableStateOf(true)
        private set

    fun impulse(velocity: Float) {
        this.velocity += velocity
        isAtRest = false
    }

    fun step(dtSeconds: Float) {
        if (isAtRest) return
        val h = FixedStepClock.STEP_SECONDS
        repeat(clock.consume(dtSeconds)) {
            velocity += (-stiffness * value - damping * velocity) * h
            value += velocity * h
        }
        val scaledVelocity = velocity / omega
        if (sqrt(value * value + scaledVelocity * scaledVelocity) < restThreshold) reset()
    }

    fun reset() {
        value = 0f
        velocity = 0f
        clock.reset()
        isAtRest = true
    }

    companion object {
        const val DEFAULT_REST_THRESHOLD = 0.5f
    }
}
