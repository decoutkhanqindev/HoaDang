package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.shared.navigation.ScreenMotion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScreenMotionTest {
    @Test
    fun `a push dims the leaving screen and not the new one`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply { onPush(isDimmed = true) }

        assertTrue(motion.isDimmedScreen(isEntering = false))
        assertFalse(motion.isDimmedScreen(isEntering = true))
    }

    @Test
    fun `a pop dims the screen coming back and not the one leaving`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply { onPop(isPredictive = false, isDimmed = true) }

        assertTrue(motion.isDimmedScreen(isEntering = true))
        assertFalse(motion.isDimmedScreen(isEntering = false))
    }

    @Test
    fun `a predictive back keeps the pop rule and marks the gesture`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply { onPop(isPredictive = true, isDimmed = true) }

        assertTrue(motion.isPredictive)
        assertTrue(motion.isDimmedScreen(isEntering = true))
    }

    @Test
    fun `a push after a predictive back clears the gesture`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply {
            onPop(isPredictive = true, isDimmed = true)
            onPush(isDimmed = true)
        }

        assertFalse(motion.isPredictive)
    }

    @Test
    fun `a crossfade or reduced motion dims nothing`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply { onPush(isDimmed = false) }

        assertFalse(motion.isDimmedScreen(isEntering = false))
        assertFalse(motion.isDimmedScreen(isEntering = true))
    }

    @Test
    fun `a night crossfade sets how long the screens take to show and hide`() {
        val motion = ScreenMotion(predictiveDurationMillis = 250).apply { onPush(isDimmed = false, fadeMillis = 800) }

        assertEquals(800, motion.fadeMillis)
        motion.onPop(isPredictive = false, isDimmed = true)
        assertEquals(500, motion.fadeMillis)
    }
}
