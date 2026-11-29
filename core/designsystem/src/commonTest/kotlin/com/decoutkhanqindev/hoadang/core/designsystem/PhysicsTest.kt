package com.decoutkhanqindev.hoadang.core.designsystem

import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.DampedOscillator
import com.decoutkhanqindev.hoadang.core.designsystem.motion.Pendulum
import com.decoutkhanqindev.hoadang.core.designsystem.motion.SmokeSystem
import com.decoutkhanqindev.hoadang.core.designsystem.motion.SpringChain
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PhysicsTest {
    private fun strike() = DampedOscillator(stiffness = 1500f, dampingRatio = 0.25f)

    private fun DampedOscillator.peakAfter(seconds: Float, frame: Float = 1f / 60f): Float {
        var peak = 0f
        var time = 0f
        while (time < seconds) {
            step(frame)
            peak = maxOf(peak, abs(value))
            time += frame
        }
        return peak
    }

    @Test
    fun `strike oscillator settles about 300 ms after one hit`() {
        val oscillator = strike()
        oscillator.impulse(8f * sqrt(1500f))

        var time = 0f
        while (!oscillator.isAtRest && time < 2f) {
            oscillator.step(1f / 60f)
            time += 1f / 60f
        }

        assertTrue(oscillator.isAtRest)
        assertTrue(time in 0.2f..0.4f, "settled after $time s")
        assertEquals(0f, oscillator.value)
    }

    @Test
    fun `two hits at once double the amplitude`() {
        val single = strike().apply { impulse(300f) }.peakAfter(0.2f)
        val double = strike().apply {
            impulse(300f)
            impulse(300f)
        }.peakAfter(0.2f)

        assertEquals(2f * single, double, single * 0.01f)
    }

    @Test
    fun `a hit during a bounce adds to the running spring instead of restarting it`() {
        val oscillator = strike()
        oscillator.impulse(300f)
        oscillator.step(0.02f)
        val before = oscillator.value

        oscillator.impulse(300f)

        assertEquals(before, oscillator.value)
        assertFalse(oscillator.isAtRest)
    }

    @Test
    fun `oscillator gives the same motion at 60 Hz and 120 Hz`() {
        val at60 = strike().apply { impulse(300f) }
        val at120 = strike().apply { impulse(300f) }

        repeat(15) { at60.step(1f / 60f) }
        repeat(30) { at120.step(1f / 120f) }

        assertEquals(at60.value, at120.value, 0.05f)
    }

    @Test
    fun `a long frame is clamped to one thirtieth of a second`() {
        val clamped = strike().apply { impulse(300f) }
        val reference = strike().apply { impulse(300f) }

        clamped.step(1f)
        reference.step(1f / 30f)

        assertEquals(reference.value, clamped.value)
    }

    @Test
    fun `tassel pendulum period is about 0_68 s`() {
        val tassel = Pendulum(AppMotion.Physics.TasselLengthDp, AppMotion.Physics.TasselDampingRatio)
        tassel.swing(10f)

        val crossings = mutableListOf<Float>()
        var previous = tassel.angleDegrees
        var time = 0f
        while (crossings.size < 3 && time < 5f) {
            tassel.step(1f / 240f)
            time += 1f / 240f
            val angle = tassel.angleDegrees
            if (previous < 0f && angle >= 0f) crossings += time
            previous = angle
        }

        assertEquals(0.68f, tassel.periodSeconds, 0.68f * 0.05f)
        assertEquals(0.68f, crossings[2] - crossings[1], 0.68f * 0.05f)
    }

    @Test
    fun `bell pendulum period is about 1 s`() {
        val bell = Pendulum(AppMotion.Physics.BellLengthDp, AppMotion.Physics.BellDampingRatio)

        assertEquals(1f, bell.periodSeconds, 0.05f)
    }

    @Test
    fun `pendulum swings to the given amplitude and comes to rest`() {
        val bell = Pendulum(AppMotion.Physics.BellLengthDp, AppMotion.Physics.BellDampingRatio)
        bell.swing(6f)

        var peak = 0f
        var time = 0f
        while (!bell.isAtRest && time < 30f) {
            bell.step(1f / 60f)
            peak = maxOf(peak, abs(bell.angleDegrees))
            time += 1f / 60f
        }

        assertEquals(6f, peak, 0.6f)
        assertTrue(bell.isAtRest)
        assertEquals(0f, bell.angleDegrees)
    }

    @Test
    fun `pivot pushed right swings the pendulum left`() {
        val tassel = Pendulum(AppMotion.Physics.TasselLengthDp, AppMotion.Physics.TasselDampingRatio)

        repeat(3) { tassel.step(1f / 60f, pivotAccelerationDp = 2000f) }

        assertTrue(tassel.angleDegrees < 0f)
        assertFalse(tassel.isAtRest)
    }

    @Test
    fun `smoke with the same seed gives the same particles`() {
        val first = SmokeSystem(seed = 7)
        val second = SmokeSystem(seed = 7)

        repeat(240) {
            first.step(1f / 60f)
            second.step(1f / 60f)
        }

        assertTrue(first.particles.isNotEmpty())
        assertEquals(first.particles.size, second.particles.size)
        first.particles.zip(second.particles).forEach { (a, b) ->
            assertEquals(a.x, b.x)
            assertEquals(a.y, b.y)
            assertEquals(a.radius, b.radius)
            assertEquals(a.alpha, b.alpha)
        }
    }

    @Test
    fun `smoke with another seed gives other particles`() {
        val first = SmokeSystem(seed = 7)
        val second = SmokeSystem(seed = 8)

        repeat(120) {
            first.step(1f / 60f)
            second.step(1f / 60f)
        }

        assertNotEquals(first.particles.map { it.x }, second.particles.map { it.x })
    }

    @Test
    fun `smoke never holds more than 48 particles`() {
        val smoke = SmokeSystem(seed = 1, emitPerSecond = 100f)

        repeat(300) {
            smoke.step(1f / 60f)
            assertTrue(smoke.particles.size <= 48)
        }

        assertEquals(48, smoke.particles.size)
    }

    @Test
    fun `smoke rises and grows and fades within the token ranges`() {
        val smoke = SmokeSystem(seed = 3)

        repeat(300) { smoke.step(1f / 60f) }

        smoke.particles.forEach { particle ->
            assertTrue(particle.y <= 0f)
            assertTrue(particle.radius in SmokeSystem.START_RADIUS_DP..SmokeSystem.END_RADIUS_DP)
            assertTrue(particle.alpha in 0f..SmokeSystem.START_ALPHA)
        }
    }

    @Test
    fun `bead chain trails the leader by at most 40 ms and settles on the target`() {
        val chain = SpringChain(count = 5)
        chain.moveTo(10f)

        repeat(7) { chain.step(1f / 240f) }

        assertTrue(chain.offset(0) > 0f)
        assertEquals(0f, chain.offset(4))

        var time = 0f
        while (!chain.isAtRest && time < 3f) {
            chain.step(1f / 60f)
            time += 1f / 60f
        }

        assertTrue(chain.isAtRest)
        repeat(5) { assertEquals(10f, chain.offset(it)) }
    }
}
