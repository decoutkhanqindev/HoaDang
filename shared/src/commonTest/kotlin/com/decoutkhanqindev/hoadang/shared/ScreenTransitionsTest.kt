package com.decoutkhanqindev.hoadang.shared

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation3.runtime.NavEntry
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.shared.navigation.ScreenTransitions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenTransitionsTest {
    @Test
    fun `minimal motion pushes and pops without animation`() {
        val push = ScreenTransitions.push(MotionLevel.MINIMAL, isCrossfade = false)
        val pop = ScreenTransitions.pop(MotionLevel.MINIMAL)

        assertEquals(EnterTransition.None, push.targetContentEnter)
        assertEquals(ExitTransition.None, push.initialContentExit)
        assertEquals(EnterTransition.None, pop.targetContentEnter)
        assertEquals(ExitTransition.None, pop.initialContentExit)
    }

    @Test
    fun `reduced motion fades in 150 ms`() {
        val push = ScreenTransitions.push(MotionLevel.REDUCED, isCrossfade = false)

        assertEquals(fadeIn(tween(150)), push.targetContentEnter)
        assertEquals(fadeOut(tween(150)), push.initialContentExit)
    }

    @Test
    fun `full motion slides a pushed screen instead of fading`() {
        val push = ScreenTransitions.push(MotionLevel.FULL, isCrossfade = false)

        assertNotEquals(fadeIn(tween(150)), push.targetContentEnter)
        assertNotEquals(EnterTransition.None, push.targetContentEnter)
        assertEquals(0f, push.targetContentZIndex)
    }

    @Test
    fun `leaving the splash crossfades in 250 ms`() {
        val push = ScreenTransitions.push(MotionLevel.FULL, isCrossfade = true)

        assertEquals(fadeIn(tween(250)), push.targetContentEnter)
        assertEquals(fadeOut(tween(250)), push.initialContentExit)
    }

    @Test
    fun `going back draws the returning screen below the leaving one`() {
        MotionLevel.entries.forEach { level ->
            assertEquals(-1f, ScreenTransitions.pop(level).targetContentZIndex)
            assertEquals(-1f, ScreenTransitions.predictivePop(level).targetContentZIndex)
        }
    }

    @Test
    fun `only entries marked for crossfade crossfade`() {
        val marked = NavEntry(key = "splash", metadata = ScreenTransitions.crossfadeMetadata) {}
        val plain = NavEntry(key = "detail") {}

        assertTrue(ScreenTransitions.isCrossfade(marked))
        assertFalse(ScreenTransitions.isCrossfade(plain))
        assertFalse(ScreenTransitions.isCrossfade(null))
    }

    @Test
    fun `switching between day and night screens crossfades in 800 ms`() {
        val day = NavEntry(key = "setup") {}
        val prepare = NavEntry(key = "prepare", metadata = ScreenTransitions.nightMetadata()) {}
        val done = NavEntry(key = "done", metadata = ScreenTransitions.nightMetadata(fadeMillis = 800)) {}

        assertEquals(800, ScreenTransitions.nightFadeMillis(day, prepare))
        assertEquals(800, ScreenTransitions.nightFadeMillis(prepare, day))
        assertEquals(500, ScreenTransitions.nightFadeMillis(done, prepare))
        assertEquals(800, ScreenTransitions.nightFadeMillis(prepare, done))
        assertNull(ScreenTransitions.nightFadeMillis(day, NavEntry(key = "other") {}))
    }

    @Test
    fun `night screens fade with the calm curve both ways`() {
        val push = ScreenTransitions.push(MotionLevel.FULL, isCrossfade = false, nightFadeMillis = 800)
        val pop = ScreenTransitions.pop(MotionLevel.FULL, nightFadeMillis = 800)

        assertEquals(fadeIn(tween(800, easing = AppMotion.Easing.Calm)), push.targetContentEnter)
        assertEquals(fadeOut(tween(800, easing = AppMotion.Easing.Calm)), push.initialContentExit)
        assertEquals(fadeIn(tween(800, easing = AppMotion.Easing.Calm)), pop.targetContentEnter)
        assertEquals(-1f, pop.targetContentZIndex)
    }

    @Test
    fun `reduced motion fades night screens in 150 ms`() {
        val push = ScreenTransitions.push(MotionLevel.REDUCED, isCrossfade = false, nightFadeMillis = 800)

        assertEquals(fadeIn(tween(150)), push.targetContentEnter)
    }
}
