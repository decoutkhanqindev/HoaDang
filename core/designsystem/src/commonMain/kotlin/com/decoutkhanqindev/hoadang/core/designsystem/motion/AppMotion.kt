package com.decoutkhanqindev.hoadang.core.designsystem.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import com.decoutkhanqindev.hoadang.core.common.MotionLevel

object AppMotion {
    object DurationMillis {
        const val Tap = 100
        const val Quick = 150
        const val Base = 250
        const val Enter = 350
        const val Calm = 500
        const val Bloom = 600
        const val Ripple = 900
        const val Stagger = 80
    }

    object Easing {
        val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
        val Enter = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
        val Exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
        val Calm = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
    }

    object Spring {
        fun <T> press(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 1500f)
        const val BeadDampingRatio = 0.85f
        const val BeadStiffness = 400f

        fun <T> bead(): SpringSpec<T> = spring(dampingRatio = BeadDampingRatio, stiffness = BeadStiffness)
        fun <T> sheet(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 400f)
        const val StrikeDampingRatio = 0.25f
        const val StrikeStiffness = 1500f

        fun <T> strike(): SpringSpec<T> = spring(dampingRatio = StrikeDampingRatio, stiffness = StrikeStiffness)
        fun <T> mallet(): SpringSpec<T> = spring(dampingRatio = 0.5f, stiffness = 300f)
        fun <T> petal(): SpringSpec<T> = spring(dampingRatio = 0.75f, stiffness = 60f)
        fun <T> page(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 260f)
        fun <T> gust(): SpringSpec<T> = spring(dampingRatio = 0.45f, stiffness = 120f)
    }

    object Physics {
        const val GravityDpPerSecondSquared = 2400f
        const val TasselLengthDp = 28f
        const val TasselDampingRatio = 0.08f
        const val BellLengthDp = 60f
        const val BellDampingRatio = 0.05f
        const val FlameNoiseLowHz = 0.7f
        const val FlameNoiseHighHz = 9f
        const val SmokeParticlesPerSecond = 8
        const val SmokeMinLifeSeconds = 3.5f
        const val SmokeMaxLifeSeconds = 5f
        const val SmokeMaxParticles = 48
        const val RippleRings = 3
        const val RippleStaggerMillis = 90
        const val RippleMaxRadiusDp = 80f
        const val RippleDurationMillis = 600
    }
}

fun <T> motionSpec(
    level: MotionLevel,
    full: AnimationSpec<T>,
    reduced: AnimationSpec<T>,
): AnimationSpec<T> = when (level) {
    MotionLevel.FULL -> full
    MotionLevel.REDUCED -> reduced
    MotionLevel.MINIMAL -> snap()
}
