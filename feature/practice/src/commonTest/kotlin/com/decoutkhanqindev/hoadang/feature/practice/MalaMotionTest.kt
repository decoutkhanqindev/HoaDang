package com.decoutkhanqindev.hoadang.feature.practice

import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components.MalaMotion
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MalaMotionTest {
    private val frame = 1f / 60f

    private fun MalaMotion.count(position: Int, guruDistance: Int = 40, isRoundComplete: Boolean = false) =
        moveTo(position, guruDistance, isRoundComplete)

    private fun MalaMotion.run(maxSeconds: Float, onFrame: () -> Unit = {}) {
        var time = 0f
        while (isMoving && time < maxSeconds) {
            step(frame)
            time += frame
            onFrame()
        }
    }

    @Test
    fun `N7 a count starts one notch back and far beads follow later`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 42)
        motion.count(43)

        assertEquals(1f, motion.lagNotches(0), 0.001f)
        repeat(6) { motion.step(frame) }
        assertTrue(motion.lagNotches(9) > motion.lagNotches(0) + 0.05f)

        motion.run(maxSeconds = 2f)
        assertFalse(motion.isMoving)
        for (distance in -9..9) assertEquals(0f, motion.lagNotches(distance))
    }

    @Test
    fun `the string sags up to 2 dp in the middle of a slide and is tight again at rest`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 42)
        assertEquals(0f, motion.sagDp(0f))
        assertEquals(2f, motion.sagDp(-0.5f), 0.001f)
        motion.count(43)
        assertEquals(0f, motion.sagDp(0f), 0.001f)

        var peak = 0f
        motion.run(maxSeconds = 2f) { peak = maxOf(peak, motion.sagDp(0f)) }
        assertTrue(peak in 1.6f..2f, "sagged $peak dp")
        assertEquals(0f, motion.sagDp(0f))
        assertEquals(0f, MalaMotion(MotionLevel.REDUCED, position = 42).sagDp(-0.5f))
    }

    @Test
    fun `N7 fast counts end on the last bead`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 0)
        for (bead in 1..20) {
            motion.count(bead)
            repeat(6) { motion.step(frame) }
        }

        motion.run(maxSeconds = 2f)
        for (distance in -9..9) assertEquals(0f, motion.lagNotches(distance), 0.001f)
    }

    @Test
    fun `N7 a counted swipe keeps moving the same way after the finger lifts`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 42)
        motion.release(-0.8f)
        assertEquals(-0.8f, motion.lagNotches(0), 0.001f)
        motion.count(43)
        assertEquals(0.2f, motion.lagNotches(0), 0.001f)

        motion.run(maxSeconds = 2f) { assertTrue(motion.lagNotches(0) <= 0.2f) }
        assertEquals(0f, motion.lagNotches(0))
    }

    @Test
    fun `a swipe under the threshold goes back to its place`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 42)
        motion.release(-0.3f)

        motion.run(maxSeconds = 2f)
        assertFalse(motion.isMoving)
        assertEquals(0f, motion.lagNotches(0))
    }

    @Test
    fun `N5 and N6 the round end sends two ripples 90 ms apart and swings the tassel 10 degrees`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 107)
        motion.count(108, guruDistance = 0, isRoundComplete = true)

        repeat(3) { motion.step(frame) }
        assertTrue(motion.rippleProgress(0) > 0f)
        assertEquals(0f, motion.rippleProgress(1))

        var peak = 0f
        motion.run(maxSeconds = 15f) { peak = maxOf(peak, abs(motion.tasselDegrees)) }
        assertEquals(10f, peak, 1.5f)
        assertEquals(1f, motion.rippleProgress(0))
        assertEquals(1f, motion.rippleProgress(1))
        assertFalse(motion.isMoving)
    }

    @Test
    fun `N6 the tassel stays still while the guru bead is out of sight`() {
        val motion = MalaMotion(MotionLevel.FULL, position = 42)
        motion.count(43, guruDistance = 40)

        motion.run(maxSeconds = 2f) { assertEquals(0f, motion.tasselDegrees) }
        assertEquals(1f, motion.rippleProgress(0))
    }

    @Test
    fun `reduced level slides every bead together without tassel or ripple`() {
        val motion = MalaMotion(MotionLevel.REDUCED, position = 107)
        motion.count(108, guruDistance = 0, isRoundComplete = true)

        motion.run(maxSeconds = 2f) {
            assertEquals(motion.lagNotches(0), motion.lagNotches(9), 0.0001f)
            assertEquals(0f, motion.tasselDegrees)
        }
        assertEquals(1f, motion.rippleProgress(0))
    }

    @Test
    fun `a jump or the minimal level changes the beads at once`() {
        val jump = MalaMotion(MotionLevel.FULL, position = 42)
        jump.count(0)
        val minimal = MalaMotion(MotionLevel.MINIMAL, position = 42)
        minimal.count(43)

        assertFalse(jump.isMoving)
        assertEquals(0f, jump.lagNotches(0))
        assertFalse(minimal.isMoving)
        assertEquals(0f, minimal.lagNotches(0))
    }
}
