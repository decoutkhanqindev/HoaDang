package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MeditationSessionTest {
    private fun instantAt(dateTime: String) = LocalDateTime.parse(dateTime).toInstant(TimeZone.UTC)

    @Test
    fun `endAt returns startedAt plus plannedSeconds plus pausedTotalSeconds`() {
        val session = MeditationSession(
            startedAt = instantAt("2026-12-08T06:00"),
            plannedSeconds = 20 * 60,
            pausedAt = null,
            pausedTotalSeconds = 5 * 60,
        )
        assertEquals(instantAt("2026-12-08T06:25"), session.endAt())
    }

    @Test
    fun `intervalMinutes returns null when interval is disabled`() {
        val session = MeditationSession(
            startedAt = instantAt("2026-12-08T06:00"),
            plannedSeconds = 20 * 60,
            pausedAt = null,
            pausedTotalSeconds = 0,
        )
        val settings = MeditationSettings(
            durationMinutes = 20,
            startBellId = "bell",
            isIntervalEnabled = false,
            intervalMinutes = 5,
            intervalBellId = "interval",
            endBellId = "end",
            isPrepareEnabled = true,
        )
        assertNull(session.intervalMinutes(settings))
    }

    @Test
    fun `intervalMinutes returns null when interval is zero`() {
        val session = MeditationSession(
            startedAt = instantAt("2026-12-08T06:00"),
            plannedSeconds = 20 * 60,
            pausedAt = null,
            pausedTotalSeconds = 0,
        )
        val settings = MeditationSettings(
            durationMinutes = 20,
            startBellId = "bell",
            isIntervalEnabled = true,
            intervalMinutes = 0,
            intervalBellId = "interval",
            endBellId = "end",
            isPrepareEnabled = true,
        )
        assertNull(session.intervalMinutes(settings))
    }

    @Test
    fun `intervalMinutes returns null when interval equals session duration`() {
        val session = MeditationSession(
            startedAt = instantAt("2026-12-08T06:00"),
            plannedSeconds = 20 * 60,
            pausedAt = null,
            pausedTotalSeconds = 0,
        )
        val settings = MeditationSettings(
            durationMinutes = 20,
            startBellId = "bell",
            isIntervalEnabled = true,
            intervalMinutes = 20,
            intervalBellId = "interval",
            endBellId = "end",
            isPrepareEnabled = true,
        )
        assertNull(session.intervalMinutes(settings))
    }

    @Test
    fun `intervalMinutes returns value when interval is valid`() {
        val session = MeditationSession(
            startedAt = instantAt("2026-12-08T06:00"),
            plannedSeconds = 20 * 60,
            pausedAt = null,
            pausedTotalSeconds = 0,
        )
        val settings = MeditationSettings(
            durationMinutes = 20,
            startBellId = "bell",
            isIntervalEnabled = true,
            intervalMinutes = 5,
            intervalBellId = "interval",
            endBellId = "end",
            isPrepareEnabled = true,
        )
        assertEquals(5, session.intervalMinutes(settings))
    }
}
