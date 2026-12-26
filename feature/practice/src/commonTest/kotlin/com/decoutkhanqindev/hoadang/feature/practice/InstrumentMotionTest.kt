package com.decoutkhanqindev.hoadang.feature.practice

import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentMotion
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InstrumentMotionTest {
    private val frame = 1f / 60f

    private fun InstrumentMotion.run(maxSeconds: Float, onFrame: () -> Unit = {}): Float {
        var time = 0f
        while (isMoving && time < maxSeconds) {
            step(frame)
            time += frame
            onFrame()
        }
        return time
    }

    @Test
    fun `N1 one strike squashes the wooden fish about 4 percent and then it stands still`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.MO, MotionLevel.FULL)

        var peak = 0f
        val time = motion.run(maxSeconds = 2f) { peak = maxOf(peak, motion.squashPercent) }

        assertEquals(4f, peak, 0.5f)
        assertTrue(time in 0.28f..0.45f, "stopped after $time s")
        assertFalse(motion.isMoving)
        assertEquals(0f, motion.squashPercent)
        assertEquals(1f, motion.rippleProgress)
    }

    @Test
    fun `N2 the bell swings about 6 degrees and stays under 9 when struck once a second`() {
        val motion = InstrumentMotion()
        var first = 0f
        var peak = 0f
        repeat(30) { strike ->
            motion.strike(InstrumentValue.BELL, MotionLevel.FULL)
            repeat(60) {
                motion.step(frame)
                peak = maxOf(peak, abs(motion.angleDegrees))
            }
            if (strike == 0) first = peak
        }

        assertEquals(6f, first, 0.6f)
        assertTrue(peak < 9.2f, "swung $peak degrees")
        motion.run(maxSeconds = 30f)
        assertFalse(motion.isMoving)
        assertEquals(0f, motion.angleDegrees)
    }

    @Test
    fun `the bell body hums within 1 percent and fades out while the wooden fish and khanh do not`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.BELL, MotionLevel.FULL)
        val scales = mutableListOf<Float>()
        motion.run(maxSeconds = 30f) { scales += motion.bodyScale }

        assertTrue(scales.all { it in 1f..1.01f })
        assertTrue(scales.take(20).max() > 1.008f)
        assertTrue(scales.drop(150).max() < 1.003f)
        assertEquals(1f, motion.bodyScale)

        listOf(InstrumentValue.MO, InstrumentValue.KHANH).forEach { instrument ->
            motion.strike(instrument, MotionLevel.FULL)
            motion.run(maxSeconds = 30f) { assertEquals(1f, motion.bodyScale) }
        }
    }

    @Test
    fun `N3 the khanh swings less than the bell`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.KHANH, MotionLevel.FULL)

        var peak = 0f
        motion.run(maxSeconds = 2f) { peak = maxOf(peak, abs(motion.angleDegrees)) }

        assertEquals(3f, peak, 0.4f)
    }

    @Test
    fun `reduced level dips the wooden fish 2 percent without a ripple`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.MO, MotionLevel.REDUCED)

        assertEquals(1f, motion.rippleProgress)
        var peak = 0f
        val time = motion.run(maxSeconds = 1f) { peak = maxOf(peak, motion.squashPercent) }

        assertEquals(2f, peak, 0.1f)
        assertTrue(time <= 0.12f, "stopped after $time s")
    }

    @Test
    fun `reduced level shows one ripple for the bell and never swings it`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.BELL, MotionLevel.REDUCED)

        assertEquals(0f, motion.rippleProgress)
        motion.run(maxSeconds = 2f) { assertEquals(0f, motion.angleDegrees) }

        assertFalse(motion.isMoving)
    }

    @Test
    fun `changing the instrument stops the swing of the last one`() {
        val motion = InstrumentMotion()
        motion.strike(InstrumentValue.BELL, MotionLevel.FULL)
        repeat(20) { motion.step(frame) }

        motion.reset()

        assertFalse(motion.isMoving)
        assertEquals(0f, motion.angleDegrees)
        assertEquals(1f, motion.rippleProgress)
    }

    @Test
    fun `minimal level does not move anything`() {
        val motion = InstrumentMotion()
        InstrumentValue.entries.forEach { motion.strike(it, MotionLevel.MINIMAL) }

        assertFalse(motion.isMoving)
    }
}
