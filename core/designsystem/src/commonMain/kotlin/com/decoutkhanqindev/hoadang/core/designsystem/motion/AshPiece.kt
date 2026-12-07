package com.decoutkhanqindev.hoadang.core.designsystem.motion

import kotlin.math.cos
import kotlin.math.max

class AshPiece internal constructor(
    val length: Float,
    x: Float,
    y: Float,
    internal var velocityX: Float,
    internal var spinDegreesPerSecond: Float,
) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var angleDegrees: Float = 0f
        internal set
    var alpha: Float = 1f
        internal set
    var bounces: Int = 0
        internal set
    var isResting: Boolean = false
        internal set
    internal var velocityY: Float = 0f
    internal var tiltRadians: Float = 0f
    internal var restSeconds: Float = 0f

    val visibleLength: Float
        get() = length * max(cos(tiltRadians), LYING_FRACTION)

    companion object {
        const val LYING_FRACTION = 0.2f
    }
}
