package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.data.repository.practiceStats
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PracticeStatsTest {
    private fun session(type: PracticeType, seconds: Int, count: Int) =
        PracticeSession(id = 0, type = type, startedAt = Instant.fromEpochSeconds(0), durationSeconds = seconds, count = count)

    @Test
    fun `strikes beads rounds and minutes add up per type`() {
        val sessions = listOf(
            session(PracticeType.MO, 60, 54),
            session(PracticeType.BELL, 30, 10),
            session(PracticeType.KHANH, 30, 6),
            session(PracticeType.MALA, 500, 150),
            session(PracticeType.MALA, 400, 108),
            session(PracticeType.MEDITATION, 1250, 0),
        )

        assertEquals(
            PracticeStats(strikeCount = 70, beadCount = 258, roundCount = 2, malaMinutes = 15, meditationMinutes = 20),
            practiceStats(sessions, beadsPerRound = 108),
        )
    }

    @Test
    fun `rounds follow the current beads per round`() {
        val sessions = listOf(session(PracticeType.MALA, 60, 108))

        assertEquals(6, practiceStats(sessions, beadsPerRound = 18).roundCount)
        assertEquals(0, practiceStats(sessions, beadsPerRound = 0).roundCount)
    }

    @Test
    fun `no sessions give zero stats`() {
        assertEquals(PracticeStats(0, 0, 0, 0, 0), practiceStats(emptyList(), beadsPerRound = 108))
    }
}
