package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Pendulum(
    private val lengthDp: Float,
    dampingRatio: Float,
    gravityDpPerSecondSquared: Float = AppMotion.Physics.GravityDpPerSecondSquared,
    private val restThresholdDegrees: Float = DEFAULT_REST_THRESHOLD_DEGREES,
) {
    private val omegaSquared = gravityDpPerSecondSquared / lengthDp
    private val omega = sqrt(omegaSquared)
    private val damping = 2f * dampingRatio * omega
    private val clock = FixedStepClock()
    private var angleRadians = 0f
    private var velocityRadians = 0f

    val periodSeconds: Float = (2.0 * PI / omega).toFloat()

    val angleDegrees: Float
        get() = angleRadians.toDegrees()

    var isAtRest: Boolean by mutableStateOf(true)
        private set

    fun swing(amplitudeDegrees: Float, maxDegrees: Float = DEFAULT_MAX_DEGREES) {
        val limit = maxDegrees.toRadians()
        val room = sqrt((limit * limit - angleRadians * angleRadians).coerceAtLeast(0f)) * omega
        velocityRadians = (velocityRadians + amplitudeDegrees.toRadians() * omega).coerceIn(-room, room)
        isAtRest = false
    }

    fun step(dtSeconds: Float, pivotAccelerationDp: Float = 0f) {
        val pivot = if (abs(pivotAccelerationDp) < PIVOT_EPSILON) 0f else pivotAccelerationDp
        if (isAtRest && pivot == 0f) return
        isAtRest = false
        val h = FixedStepClock.STEP_SECONDS
        repeat(clock.consume(dtSeconds)) {
            val acceleration = -omegaSquared * sin(angleRadians) -
                damping * velocityRadians -
                pivot / lengthDp * cos(angleRadians)
            velocityRadians += acceleration * h
            angleRadians += velocityRadians * h
        }
        val scaledVelocity = velocityRadians / omega
        val amplitude = sqrt(angleRadians * angleRadians + scaledVelocity * scaledVelocity).toDegrees()
        if (pivot == 0f && amplitude < restThresholdDegrees) reset()
    }

    fun reset() {
        angleRadians = 0f
        velocityRadians = 0f
        clock.reset()
        isAtRest = true
    }

    private fun Float.toDegrees(): Float = (this * 180.0 / PI).toFloat()

    private fun Float.toRadians(): Float = (this * PI / 180.0).toFloat()

    companion object {
        const val DEFAULT_REST_THRESHOLD_DEGREES = 0.3f
        private const val DEFAULT_MAX_DEGREES = 90f
        private const val PIVOT_EPSILON = 1f
    }
}
