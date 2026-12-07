package com.decoutkhanqindev.hoadang.core.designsystem.motion

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SmokeSystem(
    seed: Int,
    private val maxParticles: Int = AppMotion.Physics.SmokeMaxParticles,
    private val emitPerSecond: Float = AppMotion.Physics.SmokeParticlesPerSecond.toFloat(),
) {
    private val random = Random(seed)
    private val pool = ArrayList<SmokeParticle>(maxParticles)
    private var emitDebt = 0f

    val particles: List<SmokeParticle>
        get() = pool

    fun step(dtSeconds: Float, isEmitting: Boolean = true) {
        val dt = dtSeconds.coerceIn(0f, FixedStepClock.MAX_FRAME_SECONDS)
        for (index in pool.lastIndex downTo 0) {
            val particle = pool[index]
            particle.ageSeconds += dt
            if (particle.ageSeconds >= particle.lifeSeconds) {
                pool.removeAt(index)
            } else {
                update(particle, dt)
            }
        }
        if (!isEmitting) {
            emitDebt = 0f
            return
        }
        emitDebt += emitPerSecond * dt
        while (emitDebt >= 1f) {
            emitDebt -= 1f
            if (pool.size < maxParticles) pool += spawn()
        }
    }

    fun clear() {
        pool.clear()
        emitDebt = 0f
    }

    private fun spawn(): SmokeParticle = SmokeParticle(
        lifeSeconds = random.between(AppMotion.Physics.SmokeMinLifeSeconds, AppMotion.Physics.SmokeMaxLifeSeconds),
        riseDpPerSecond = random.between(MIN_RISE_DP_PER_SECOND, MAX_RISE_DP_PER_SECOND),
        swayHz = random.between(MIN_SWAY_HZ, MAX_SWAY_HZ),
        phase = random.between(0f, TWO_PI),
    ).also { update(it, 0f) }

    private fun update(particle: SmokeParticle, dt: Float) {
        val progress = particle.ageSeconds / particle.lifeSeconds
        particle.y -= particle.riseDpPerSecond * (1f - BUOYANCY_LOSS * progress) * dt
        val height = -particle.y
        val sway = sin(particle.ageSeconds * particle.swayHz * TWO_PI + particle.phase)
        particle.x = sway * (MIN_SWAY_DP + height * SWAY_PER_HEIGHT)
        particle.radius = START_RADIUS_DP + (END_RADIUS_DP - START_RADIUS_DP) * progress
        particle.alpha = START_ALPHA * (1f - progress)
    }

    private fun Random.between(from: Float, until: Float): Float = from + nextFloat() * (until - from)

    companion object {
        const val MIN_RISE_DP_PER_SECOND = 18f
        const val MAX_RISE_DP_PER_SECOND = 26f
        const val START_RADIUS_DP = 2f
        const val END_RADIUS_DP = 14f
        const val START_ALPHA = 0.35f
        private const val BUOYANCY_LOSS = 0.6f
        private const val MIN_SWAY_HZ = 0.2f
        private const val MAX_SWAY_HZ = 0.4f
        private const val MIN_SWAY_DP = 1.5f
        private const val SWAY_PER_HEIGHT = 0.15f
        private const val TWO_PI = (2.0 * PI).toFloat()
    }
}
