package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs
import kotlin.math.sqrt

class SpringChain(
    private val count: Int,
    private val stiffness: Float = AppMotion.Spring.BeadStiffness,
    dampingRatio: Float = AppMotion.Spring.BeadDampingRatio,
    private val maxLagSeconds: Float = MAX_LAG_SECONDS,
    private val restThreshold: Float = DampedOscillator.DEFAULT_REST_THRESHOLD,
) {
    private val omega = sqrt(stiffness)
    private val damping = 2f * dampingRatio * omega
    private val clock = FixedStepClock()
    private val offsets = FloatArray(count)
    private val velocities = FloatArray(count)
    private val targetTimes = ArrayList<Float>()
    private val targetValues = ArrayList<Float>()
    private var elapsedSeconds = 0f
    private var settledTarget = 0f

    var isAtRest: Boolean by mutableStateOf(true)
        private set

    fun offset(index: Int): Float = offsets[index]

    fun moveTo(target: Float) {
        targetTimes += elapsedSeconds
        targetValues += target
        isAtRest = false
    }

    fun displace(distance: Float) {
        for (index in 0 until count) offsets[index] += distance
        isAtRest = false
    }

    fun step(dtSeconds: Float) {
        if (isAtRest) return
        val h = FixedStepClock.STEP_SECONDS
        repeat(clock.consume(dtSeconds)) {
            elapsedSeconds += h
            for (index in 0 until count) {
                val target = targetAt(elapsedSeconds - lagOf(index))
                velocities[index] += (-stiffness * (offsets[index] - target) - damping * velocities[index]) * h
                offsets[index] += velocities[index] * h
            }
        }
        dropSettledTargets()
        if (targetTimes.isEmpty() && isSettled()) settle()
    }

    private fun lagOf(index: Int): Float = if (count <= 1) 0f else maxLagSeconds * index / (count - 1)

    private fun targetAt(timeSeconds: Float): Float {
        var target = settledTarget
        for (index in targetTimes.indices) {
            if (targetTimes[index] <= timeSeconds) target = targetValues[index] else break
        }
        return target
    }

    private fun dropSettledTargets() {
        while (targetTimes.isNotEmpty() && targetTimes[0] <= elapsedSeconds - maxLagSeconds) {
            settledTarget = targetValues[0]
            targetTimes.removeAt(0)
            targetValues.removeAt(0)
        }
    }

    private fun isSettled(): Boolean {
        for (index in 0 until count) {
            if (abs(offsets[index] - settledTarget) + abs(velocities[index] / omega) >= restThreshold) return false
        }
        return true
    }

    private fun settle() {
        offsets.fill(settledTarget)
        velocities.fill(0f)
        clock.reset()
        isAtRest = true
    }

    companion object {
        const val MAX_LAG_SECONDS = 0.04f
    }
}
