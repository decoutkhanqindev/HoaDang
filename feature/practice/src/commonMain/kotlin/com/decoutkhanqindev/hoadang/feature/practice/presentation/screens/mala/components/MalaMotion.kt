package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.Pendulum
import com.decoutkhanqindev.hoadang.core.designsystem.motion.SpringChain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class MalaMotion(private val level: MotionLevel, private var position: Int) {
    private val isFull = level == MotionLevel.FULL
    private val chain = SpringChain(
        count = SIDE_BEADS + 1,
        maxLagSeconds = if (isFull) SpringChain.MAX_LAG_SECONDS else 0f,
    )
    private val tassel = Pendulum(AppMotion.Physics.TasselLengthDp, AppMotion.Physics.TasselDampingRatio)
    private var targetDp = 0f
    private var rippleSeconds = RIPPLE_SECONDS + RIPPLE_STAGGER_SECONDS

    var isMoving: Boolean by mutableStateOf(false)
        private set

    val tasselDegrees: Float
        get() = tassel.angleDegrees

    fun lagNotches(distance: Int): Float = (targetDp - chain.offset(abs(distance).coerceAtMost(SIDE_BEADS))) / NOTCH_DP

    fun sagDp(dragNotches: Float): Float =
        if (isFull) SAG_DP * sin(PI.toFloat() * abs(lagNotches(0) + dragNotches).coerceAtMost(1f)) else 0f

    fun rippleProgress(ring: Int): Float =
        ((rippleSeconds - ring * RIPPLE_STAGGER_SECONDS) / RIPPLE_SECONDS).coerceIn(0f, 1f)

    fun moveTo(position: Int, guruDistance: Int, isRoundComplete: Boolean) {
        val isNextBead = position - this.position == 1
        this.position = position
        if (!isNextBead || level == MotionLevel.MINIMAL) return
        targetDp += NOTCH_DP
        chain.moveTo(targetDp)
        if (isFull && isRoundComplete) {
            tassel.swing(ROUND_SWING_DEGREES, SWING_LIMIT_DEGREES)
            rippleSeconds = 0f
        } else if (isFull && guruDistance <= SIDE_BEADS) {
            tassel.swing(SLIDE_SWING_DEGREES, SWING_LIMIT_DEGREES)
        }
        isMoving = true
    }

    fun release(dragNotches: Float) {
        if (dragNotches == 0f || level == MotionLevel.MINIMAL) return
        chain.displace(-dragNotches * NOTCH_DP)
        isMoving = true
    }

    fun step(dtSeconds: Float) {
        chain.step(dtSeconds)
        tassel.step(dtSeconds)
        rippleSeconds += dtSeconds
        isMoving = !chain.isAtRest || !tassel.isAtRest || rippleSeconds < RIPPLE_SECONDS + RIPPLE_STAGGER_SECONDS
    }

    companion object {
        const val NOTCH_DP = 36.65f
        const val SIDE_BEADS = 9
        const val RIPPLE_RINGS = 2
        private const val SAG_DP = 2f
        private const val RIPPLE_SECONDS = AppMotion.DurationMillis.Ripple / 1000f
        private const val RIPPLE_STAGGER_SECONDS = AppMotion.Physics.RippleStaggerMillis / 1000f
        private const val ROUND_SWING_DEGREES = 10f
        private const val SLIDE_SWING_DEGREES = 5f
        private const val SWING_LIMIT_DEGREES = 14f
    }
}
