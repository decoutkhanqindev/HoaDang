package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.random.Random

class IncenseSystem(seed: Int) {
    private val random = Random(seed)
    private val pieces = ArrayList<AshPiece>(MAX_PIECES)
    private val clock = FixedStepClock()
    private var breakFrom = Float.NaN
    private var lastBurned = Float.NaN
    private var breakGap = nextBreakGap()

    val smoke = SmokeSystem(seed)

    val ashPieces: List<AshPiece>
        get() = pieces

    var ashFraction: Float = 0f
        private set

    var emberSeconds: Float = 0f
        private set

    var unitDp: Float = 1f

    var isAtRest: Boolean by mutableStateOf(true)
        private set

    val emberScale: Float
        get() = 1f + BREATH_SCALE * 0.5f * (1f - cos(TWO_PI * emberSeconds / BREATH_SECONDS))

    val emberTwinkle: Float
        get() = 1f - TWINKLE_DEPTH * 0.5f * (1f - cos(TWO_PI * emberSeconds * TWINKLE_HZ))

    fun step(dtSeconds: Float, burnedFraction: Float, isBurning: Boolean, hasPhysics: Boolean) {
        val dt = dtSeconds.coerceIn(0f, FixedStepClock.MAX_FRAME_SECONDS)
        if (isBurning) emberSeconds = (emberSeconds + dt) % BREATH_SECONDS
        if (hasPhysics) {
            smoke.step(dt, isEmitting = isBurning)
            growAsh(burnedFraction.coerceIn(0f, 1f), isBurning)
            repeat(clock.consume(dt)) { stepPieces(FixedStepClock.STEP_SECONDS) }
        } else {
            clear()
        }
        isAtRest = !isBurning && smoke.particles.isEmpty() && pieces.isEmpty()
    }

    fun clear() {
        smoke.clear()
        pieces.clear()
        clock.reset()
        breakFrom = Float.NaN
        lastBurned = Float.NaN
        ashFraction = 0f
    }

    private fun growAsh(burned: Float, isBurning: Boolean) {
        if (breakFrom.isNaN() || burned < breakFrom || burned - lastBurned >= breakGap) breakFrom = burned
        lastBurned = burned
        ashFraction = burned - breakFrom
        if (!isBurning || ashFraction < breakGap) return
        if (pieces.size < MAX_PIECES) pieces += spawnPiece(burned)
        breakFrom = burned
        ashFraction = 0f
        breakGap = nextBreakGap()
    }

    private fun spawnPiece(burned: Float): AshPiece {
        val length = ashFraction * STICK_LENGTH
        val side = if (random.nextBoolean()) 1f else -1f
        return AshPiece(
            length = length,
            x = STICK_X,
            y = tipY(burned) - length / 2f,
            velocityX = side * random.between(MIN_DRIFT, MAX_DRIFT),
            spinDegreesPerSecond = side * random.between(MIN_SPIN, MAX_SPIN),
        )
    }

    private fun stepPieces(h: Float) {
        val gravity = AppMotion.Physics.GravityDpPerSecondSquared / unitDp
        for (index in pieces.lastIndex downTo 0) {
            val piece = pieces[index]
            piece.tiltRadians = min(piece.tiltRadians + TILT_RADIANS_PER_SECOND * h, HALF_PI)
            if (piece.isResting) {
                piece.restSeconds += h
                piece.alpha = 1f - piece.restSeconds / FADE_SECONDS
                if (piece.alpha <= 0f) pieces.removeAt(index)
                continue
            }
            piece.velocityY += gravity * h
            piece.x += piece.velocityX * h
            piece.y += piece.velocityY * h
            piece.angleDegrees += piece.spinDegreesPerSecond * h
            if (piece.y >= ASH_BED_Y && piece.velocityY > 0f) land(piece)
        }
    }

    private fun land(piece: AshPiece) {
        piece.y = ASH_BED_Y
        if (piece.bounces == 0) {
            piece.bounces = 1
            piece.velocityY = -piece.velocityY * RESTITUTION
            piece.velocityX *= RESTITUTION
            piece.spinDegreesPerSecond *= RESTITUTION
        } else {
            piece.isResting = true
            piece.velocityY = 0f
            piece.velocityX = 0f
            piece.spinDegreesPerSecond = 0f
        }
    }

    private fun nextBreakGap(): Float = random.between(MIN_BREAK_GAP, MAX_BREAK_GAP)

    private fun Random.between(from: Float, until: Float): Float = from + nextFloat() * (until - from)

    companion object {
        const val STICK_X = 150f
        const val STICK_TOP = 40f
        const val STICK_LENGTH = 300f
        const val ASH_BED_Y = 333f
        const val MIN_BREAK_GAP = 0.18f
        const val MAX_BREAK_GAP = 0.22f
        const val RESTITUTION = 0.25f
        const val FADE_SECONDS = 2f
        const val BREATH_SECONDS = 4f
        const val BREATH_SCALE = 0.08f
        const val TWINKLE_HZ = 1f
        const val TWINKLE_DEPTH = 0.1f
        private const val MAX_PIECES = 4
        private const val MIN_DRIFT = 8f
        private const val MAX_DRIFT = 24f
        private const val MIN_SPIN = 20f
        private const val MAX_SPIN = 60f
        private const val TILT_RADIANS_PER_SECOND = 4.5f
        private const val TWO_PI = (2.0 * PI).toFloat()
        private const val HALF_PI = (PI / 2.0).toFloat()

        fun tipY(burnedFraction: Float): Float = STICK_TOP + STICK_LENGTH * burnedFraction.coerceIn(0f, 1f)
    }
}
