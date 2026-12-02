package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.platform.bell.SessionBellMark
import com.decoutkhanqindev.hoadang.core.platform.bell.sessionBellMarks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class SessionBellMarksTest {
    private val start = Instant.parse("2026-12-02T10:00:00Z")

    @Test
    fun `a twenty minute session rings every five minutes and at the end`() {
        assertEquals(
            listOf(
                SessionBellMark(start + 5.minutes, isEnd = false),
                SessionBellMark(start + 10.minutes, isEnd = false),
                SessionBellMark(start + 15.minutes, isEnd = false),
                SessionBellMark(start + 20.minutes, isEnd = true),
            ),
            sessionBellMarks(now = start, endAt = start + 20.minutes, durationMinutes = 20, intervalMinutes = 5),
        )
    }

    @Test
    fun `without interval bells only the end rings`() {
        assertEquals(
            listOf(SessionBellMark(start + 20.minutes, isEnd = true)),
            sessionBellMarks(now = start, endAt = start + 20.minutes, durationMinutes = 20, intervalMinutes = null),
        )
    }

    @Test
    fun `after a pause the marks keep counting from the shifted start`() {
        val endAt = start + 23.minutes
        assertEquals(
            listOf(
                SessionBellMark(start + 13.minutes, isEnd = false),
                SessionBellMark(start + 18.minutes, isEnd = false),
                SessionBellMark(endAt, isEnd = true),
            ),
            sessionBellMarks(now = start + 12.minutes, endAt = endAt, durationMinutes = 20, intervalMinutes = 5),
        )
    }

    @Test
    fun `an interval that does not divide the session stops before the end`() {
        assertEquals(
            listOf(
                SessionBellMark(start + 15.minutes, isEnd = false),
                SessionBellMark(start + 20.minutes, isEnd = true),
            ),
            sessionBellMarks(now = start, endAt = start + 20.minutes, durationMinutes = 20, intervalMinutes = 15),
        )
    }

    @Test
    fun `a session that already ended has no marks`() {
        assertEquals(
            emptyList(),
            sessionBellMarks(now = start + 21.minutes, endAt = start + 20.minutes, durationMinutes = 20, intervalMinutes = 5),
        )
    }
}
