package com.decoutkhanqindev.hoadang.core.domain.bell

import com.decoutkhanqindev.hoadang.core.domain.model.BellMark
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.ceil

object BellPlanner {
    private const val MIN_INTERVAL_MINUTES = 15
    private const val MINUTES_PER_DAY = 1440

    fun plan(now: LocalDateTime, settings: MindfulnessSettings, limits: NotificationLimits): BellPlan {
        if (!settings.isEnabled || settings.days.isEmpty()) {
            return BellPlan(null, emptyList(), settings.bellId, false)
        }

        val interval = maxOf(MIN_INTERVAL_MINUTES, settings.intervalMinutes)
        val startMinute = settings.windowStart.hour * 60 + settings.windowStart.minute
        val endMinute = settings.windowEnd.hour * 60 + settings.windowEnd.minute

        val nextAt = findNextAt(now, settings, interval, startMinute, endMinute)

        val dailyMarks = if (limits.repeatingBellBudget != null) {
            computeDailyMarks(settings.days, limits.repeatingBellBudget, interval, startMinute, endMinute)
        } else {
            emptyList<BellMark>() to false
        }

        return BellPlan(nextAt, dailyMarks.first, settings.bellId, dailyMarks.second)
    }

    private fun computeWindowMinutes(
        interval: Int,
        startMinute: Int,
        endMinute: Int
    ): List<Int> {
        val minutes = mutableListOf<Int>()
        val adjustedEnd = if (endMinute <= startMinute) endMinute + MINUTES_PER_DAY else endMinute

        var m = startMinute
        while (m < adjustedEnd) {
            minutes.add(m)
            m += interval
        }
        return minutes
    }

    private fun findNextAt(
        now: LocalDateTime,
        settings: MindfulnessSettings,
        interval: Int,
        startMinute: Int,
        endMinute: Int
    ): LocalDateTime? {
        val searchStart = now.date.minus(1, DateTimeUnit.DAY)
        val searchEnd = now.date.plus(8, DateTimeUnit.DAY)

        val windowMinutes = computeWindowMinutes(interval, startMinute, endMinute)

        var current = searchStart
        while (current <= searchEnd) {
            if (current.dayOfWeek in settings.days &&
                (settings.skipUntil == null || current > settings.skipUntil)) {
                for (m in windowMinutes) {
                    val markDay = if (m >= MINUTES_PER_DAY) current.plus(1, DateTimeUnit.DAY) else current
                    val markTime = LocalTime(m % MINUTES_PER_DAY / 60, m % MINUTES_PER_DAY % 60)
                    val at = LocalDateTime(markDay, markTime)
                    if (at > now) {
                        return at
                    }
                }
            }
            current = current.plus(1, DateTimeUnit.DAY)
        }
        return null
    }

    private fun computeDailyMarks(
        days: Set<DayOfWeek>,
        budget: Int,
        interval: Int,
        startMinute: Int,
        endMinute: Int
    ): Pair<List<BellMark>, Boolean> {
        val windowMinutes = computeWindowMinutes(interval, startMinute, endMinute)
        if (windowMinutes.isEmpty()) return emptyList<BellMark>() to false

        val hasAllDays = days.size == 7
        val marksPerWindow = windowMinutes.size

        val k = findK(marksPerWindow, days.size, budget)
        val isThinned = k > 1

        val thinnedMinutes = windowMinutes.filterIndexed { i, _ -> i % k == 0 }
        val thinnedTimes = thinnedMinutes.map { m ->
            LocalTime(m % MINUTES_PER_DAY / 60, m % MINUTES_PER_DAY % 60)
        }

        val marks = if (hasAllDays) {
            thinnedTimes.sorted().map { BellMark(null, it) }
        } else {
            val sortedDays = days.sortedBy { it.ordinal }
            sortedDays.flatMap { dayOfWeek ->
                thinnedMinutes.map { m ->
                    val nextDay = m >= MINUTES_PER_DAY
                    val dow = if (nextDay) {
                        val nextOrdinal = (dayOfWeek.ordinal + 1) % 7
                        DayOfWeek.entries[nextOrdinal]
                    } else {
                        dayOfWeek
                    }
                    val time = LocalTime(m % MINUTES_PER_DAY / 60, m % MINUTES_PER_DAY % 60)
                    BellMark(dow, time)
                }
            }.sortedWith(compareBy({ it.dayOfWeek?.ordinal ?: -1 }, { it.time }))
        }

        return marks to isThinned
    }

    private fun findK(marksPerWindow: Int, numDays: Int, budget: Int): Int {
        var k = 1
        val multiplier = if (numDays == 7) 1 else numDays
        while (ceil(marksPerWindow.toDouble() / k) * multiplier > budget) {
            k++
        }
        return k
    }
}
