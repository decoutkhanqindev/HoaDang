package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.DampedOscillator
import com.decoutkhanqindev.hoadang.core.designsystem.motion.Pendulum
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

class InstrumentMotion {
    private val squash = DampedOscillator(
        stiffness = AppMotion.Spring.StrikeStiffness,
        dampingRatio = AppMotion.Spring.StrikeDampingRatio,
        restThreshold = SQUASH_REST_PERCENT,
    )
    private val pendulum = Pendulum(AppMotion.Physics.BellLengthDp, AppMotion.Physics.BellDampingRatio)
    private var dipSeconds = DIP_SECONDS
    private var humSeconds = HUM_SECONDS
    private var rippleSeconds = 0f
    private var rippleDuration = 0f

    var isMoving: Boolean by mutableStateOf(false)
        private set

    val squashPercent: Float
        get() = squash.value + if (dipSeconds < DIP_SECONDS) DIP_PERCENT * sin(PI.toFloat() * dipSeconds / DIP_SECONDS) else 0f

    val angleDegrees: Float
        get() = pendulum.angleDegrees

    val bodyScale: Float
        get() = if (humSeconds < HUM_SECONDS) {
            1f + HUM_SCALE * exp(-humSeconds / HUM_FADE_SECONDS) * (1f - cos(2f * PI.toFloat() * HUM_HZ * humSeconds)) / 2f
        } else {
            1f
        }

    val rippleProgress: Float
        get() = if (rippleSeconds < rippleDuration) rippleSeconds / rippleDuration else 1f

    fun strike(instrument: InstrumentValue, level: MotionLevel) {
        if (level == MotionLevel.MINIMAL) return
        val isFull = level == MotionLevel.FULL
        when (instrument) {
            InstrumentValue.MO -> if (isFull) squash.impulse(SQUASH_IMPULSE) else dipSeconds = 0f
            InstrumentValue.BELL -> if (isFull) {
                pendulum.swing(BELL_SWING_DEGREES, BELL_SWING_DEGREES * SWING_LIMIT_FACTOR)
                humSeconds = 0f
            }
            InstrumentValue.KHANH -> if (isFull) pendulum.swing(KHANH_SWING_DEGREES, KHANH_SWING_DEGREES * SWING_LIMIT_FACTOR)
        }
        if (isFull || instrument != InstrumentValue.MO) {
            rippleSeconds = 0f
            rippleDuration = if (instrument == InstrumentValue.MO) MO_RIPPLE_SECONDS else AppMotion.DurationMillis.Ripple / 1000f
        }
        isMoving = true
    }

    fun step(dtSeconds: Float) {
        squash.step(dtSeconds)
        pendulum.step(dtSeconds)
        dipSeconds += dtSeconds
        humSeconds += dtSeconds
        rippleSeconds += dtSeconds
        isMoving = !squash.isAtRest || !pendulum.isAtRest || dipSeconds < DIP_SECONDS || rippleSeconds < rippleDuration
    }

    fun reset() {
        squash.reset()
        pendulum.reset()
        dipSeconds = DIP_SECONDS
        humSeconds = HUM_SECONDS
        rippleSeconds = rippleDuration
        isMoving = false
    }

    companion object {
        const val CHORD_MILLIS = 50L
        private const val SQUASH_IMPULSE = 218f
        private const val SQUASH_REST_PERCENT = 0.4f
        private const val DIP_PERCENT = 2f
        private const val DIP_SECONDS = 0.1f
        private const val HUM_SECONDS = 4f
        private const val HUM_FADE_SECONDS = 1.4f
        private const val HUM_HZ = 9f
        private const val HUM_SCALE = 0.01f
        private const val MO_RIPPLE_SECONDS = 0.3f
        private const val BELL_SWING_DEGREES = 6f
        private const val KHANH_SWING_DEGREES = 3f
        private const val SWING_LIMIT_FACTOR = 1.5f
    }
}
