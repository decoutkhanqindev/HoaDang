package com.decoutkhanqindev.hoadang.core.designsystem.motion

class SmokeParticle internal constructor(
    internal val lifeSeconds: Float,
    internal val riseDpPerSecond: Float,
    internal val swayHz: Float,
    internal val phase: Float,
) {
    var x: Float = 0f
        internal set
    var y: Float = 0f
        internal set
    var radius: Float = 0f
        internal set
    var alpha: Float = 0f
        internal set
    internal var ageSeconds: Float = 0f
}
