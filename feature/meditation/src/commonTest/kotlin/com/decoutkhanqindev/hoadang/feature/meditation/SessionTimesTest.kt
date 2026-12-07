package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.SessionTimes
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.endAt
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.hasCrossedIntervalMark
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.timesAt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SessionTimesTest {
    private val resumed = MeditationSession(
        startedAt = instantAt("2026-12-08T06:30"),
        plannedSeconds = 20 * 60,
        pausedAt = null,
        pausedTotalSeconds = 3 * 60,
    )

    @Test
    fun `F11-1 a three minute pause is left out of the elapsed time`() {
        assertEquals(SessionTimes(remainingSeconds = 13 * 60, elapsedSeconds = 7 * 60), resumed.timesAt(instantAt("2026-12-08T06:40")))
    }

    @Test
    fun `a paused session stops counting at the pause`() {
        val paused = resumed.copy(pausedAt = instantAt("2026-12-08T06:38"), pausedTotalSeconds = 0)

        assertEquals(SessionTimes(remainingSeconds = 12 * 60, elapsedSeconds = 8 * 60), paused.timesAt(instantAt("2026-12-08T06:45")))
    }

    @Test
    fun `an overdue session is clamped to its planned length`() {
        assertEquals(SessionTimes(remainingSeconds = 0, elapsedSeconds = 20 * 60), resumed.timesAt(instantAt("2026-12-08T08:00")))
    }

    @Test
    fun `the end moves later by the paused time`() {
        assertEquals(instantAt("2026-12-08T06:53"), resumed.endAt())
    }

    @Test
    fun `F11-2 the interval bell rings on each mark but not on the end`() {
        assertTrue(hasCrossedIntervalMark(fromSeconds = 299, toSeconds = 300, intervalSeconds = 300, plannedSeconds = 1200))
        assertTrue(hasCrossedIntervalMark(fromSeconds = 295, toSeconds = 305, intervalSeconds = 300, plannedSeconds = 1200))
        assertFalse(hasCrossedIntervalMark(fromSeconds = 300, toSeconds = 301, intervalSeconds = 300, plannedSeconds = 1200))
        assertFalse(hasCrossedIntervalMark(fromSeconds = 1199, toSeconds = 1200, intervalSeconds = 300, plannedSeconds = 1200))
        assertFalse(hasCrossedIntervalMark(fromSeconds = 0, toSeconds = 10, intervalSeconds = 0, plannedSeconds = 1200))
    }
}
