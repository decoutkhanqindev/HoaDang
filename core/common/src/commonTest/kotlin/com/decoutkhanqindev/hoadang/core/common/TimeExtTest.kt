package com.decoutkhanqindev.hoadang.core.common

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class TimeExtTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    @Test
    fun `untilMidnight counts to the start of the next day in the given zone`() {
        val zone = TimeZone.of("Asia/Ho_Chi_Minh")
        val clock = FixedClock(LocalDateTime.parse("2026-12-08T22:30").toInstant(zone))

        assertEquals(1.hours + 30.minutes, clock.untilMidnight(zone))
    }

    @Test
    fun `untilMidnight at midnight waits a whole day`() {
        val clock = FixedClock(LocalDateTime.parse("2026-12-09T00:00").toInstant(TimeZone.UTC))

        assertEquals(24.hours, clock.untilMidnight(TimeZone.UTC))
    }
}
