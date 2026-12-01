package com.decoutkhanqindev.hoadang.core.domain.reminder

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.anniversary.anniversaryDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationKind
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.occurrence.moonDayPrayerId
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus

object ReminderPlanner {
    private const val MAX_PEOPLE_WITH_PLACEHOLDER = 16
    private val MOON_DAY_MORNING_TIME: LocalTime = LocalTime(6, 0)

    fun plan(input: ReminderPlanInput): List<PlannedNotification> {
        val today = input.now.date
        val end = today.plus(input.limits.horizonDays, DateTimeUnit.DAY)

        val allNotifications = mutableListOf<PlannedNotification>()
        val occasionNotifications = mutableListOf<PlannedNotification>()

        if (input.settings.isMoonDaysEnabled) {
            allNotifications.addAll(computeMoonDayNotifications(today, end, input))
        }

        if (input.settings.isOccasionsEnabled) {
            val occasionNotifs = computeOccasionNotifications(today, end, input)
            allNotifications.addAll(occasionNotifs)
            occasionNotifications.addAll(occasionNotifs)
        }

        if (input.settings.isAnniversariesEnabled) {
            allNotifications.addAll(computeAnniversaryNotifications(today, end, input))
        }

        allNotifications.addAll(computePersonalEventNotifications(today, end, input))

        val occasionDates = occasionNotifications.map { it.date }.toSet()

        val filtered = allNotifications.filter { it.at > input.now && it.at.date <= end }

        val afterMerge = filtered.filterNot {
            (it.kind == NotificationKind.MOON_DAY_EVE || it.kind == NotificationKind.MOON_DAY_MORNING) &&
            it.date in occasionDates
        }

        val capped = enforceMoonOccasionCap(afterMerge)

        val sorted = capped.sortedWith(compareBy({ it.at }, { priority(it.kind) }, { it.id }))

        return if (input.limits.pendingBudget != null) {
            applyBudget(sorted, input.limits.pendingBudget, input.bellMarkCount)
        } else {
            sorted
        }
    }

    private fun computeMoonDayNotifications(
        today: LocalDate,
        end: LocalDate,
        input: ReminderPlanInput
    ): List<PlannedNotification> {
        val notifications = mutableListOf<PlannedNotification>()
        val searchEnd = end.plus(1, DateTimeUnit.DAY)

        var current = today
        while (current <= searchEnd) {
            val lunar = LunarCalendar.toLunar(current)
            if (lunar.day == 1 || lunar.day == 15) {
                val prayerId = input.occasions.moonDayPrayerId(lunar.day)
                val target = NotificationTarget.Prayer(prayerId, current)

                notifications.add(PlannedNotification(
                    id = "moon_eve:$current",
                    at = LocalDateTime(current.minus(1, DateTimeUnit.DAY), input.settings.moonDayTime),
                    kind = NotificationKind.MOON_DAY_EVE,
                    date = current,
                    lunar = lunar,
                    name = null,
                    daysBefore = 1,
                    target = target
                ))

                if (input.settings.isMoonDayMorningEnabled) {
                    notifications.add(PlannedNotification(
                        id = "moon_morning:$current",
                        at = LocalDateTime(current, MOON_DAY_MORNING_TIME),
                        kind = NotificationKind.MOON_DAY_MORNING,
                        date = current,
                        lunar = lunar,
                        name = null,
                        daysBefore = 0,
                        target = target
                    ))
                }
            }
            current = current.plus(1, DateTimeUnit.DAY)
        }
        return notifications
    }

    private fun computeOccasionNotifications(
        today: LocalDate,
        end: LocalDate,
        input: ReminderPlanInput
    ): List<PlannedNotification> {
        val notifications = mutableListOf<PlannedNotification>()
        val maxDaysBefore = input.settings.occasionDaysBefore.maxOrNull() ?: 0
        val searchEnd = end.plus(maxDaysBefore, DateTimeUnit.DAY)

        for (o in input.occasions) {
            if (o.rule is OccasionDateRule.LunarMonthly) continue
            if (input.settings.occasionEnabled[o.id] ?: o.isReminderDefault) {
                for (d in o.rule.datesBetween(today, searchEnd)) {
                    for (n in input.settings.occasionDaysBefore) {
                        val atDate = d.minus(n, DateTimeUnit.DAY)
                        notifications.add(PlannedNotification(
                            id = "occasion:${o.id}:$d:$n",
                            at = LocalDateTime(atDate, input.settings.occasionTime),
                            kind = NotificationKind.OCCASION,
                            date = d,
                            lunar = LunarCalendar.toLunar(d),
                            name = o.name,
                            daysBefore = n,
                            target = NotificationTarget.Festival(o.id)
                        ))
                    }
                }
            }
        }
        return notifications
    }

    private fun computeAnniversaryNotifications(
        today: LocalDate,
        end: LocalDate,
        input: ReminderPlanInput
    ): List<PlannedNotification> {
        val notifications = mutableListOf<PlannedNotification>()
        val todayLunar = LunarCalendar.toLunar(today)

        for (deceased in input.deceased) {
            val y0 = maxOf(todayLunar.year, deceased.deathDate.year + 1)
            for (y in y0..y0 + 2) {
                val d = anniversaryDate(deceased.deathDate, y, input.anniversaryRules) ?: continue

                val reminder = deceased.reminder
                notifications.add(PlannedNotification(
                    id = "anniversary:${deceased.id}:$d:${reminder.daysBefore}",
                    at = LocalDateTime(d.minus(reminder.daysBefore, DateTimeUnit.DAY), reminder.time),
                    kind = NotificationKind.ANNIVERSARY,
                    date = d,
                    lunar = LunarCalendar.toLunar(d),
                    name = deceased.fullName,
                    daysBefore = reminder.daysBefore,
                    target = NotificationTarget.Memorial(deceased.id)
                ))

                if (reminder.isEveningBeforeEnabled) {
                    notifications.add(PlannedNotification(
                        id = "anniversary_evening:${deceased.id}:$d",
                        at = LocalDateTime(d.minus(1, DateTimeUnit.DAY), reminder.eveningTime),
                        kind = NotificationKind.ANNIVERSARY_EVENING,
                        date = d,
                        lunar = LunarCalendar.toLunar(d),
                        name = deceased.fullName,
                        daysBefore = 1,
                        target = NotificationTarget.Memorial(deceased.id)
                    ))
                }
            }
        }
        return notifications
    }

    private fun computePersonalEventNotifications(
        today: LocalDate,
        end: LocalDate,
        input: ReminderPlanInput
    ): List<PlannedNotification> {
        val notifications = mutableListOf<PlannedNotification>()

        for (event in input.events) {
            val n = event.reminder.daysBefore
            val searchEnd = end.plus(n, DateTimeUnit.DAY)
            for (d in event.datesBetween(today, searchEnd)) {
                notifications.add(PlannedNotification(
                    id = "event:${event.id}:$d:$n",
                    at = LocalDateTime(d.minus(n, DateTimeUnit.DAY), event.reminder.time),
                    kind = NotificationKind.PERSONAL_EVENT,
                    date = d,
                    lunar = LunarCalendar.toLunar(d),
                    name = event.title,
                    daysBefore = n,
                    target = NotificationTarget.PersonalEvent(event.id)
                ))
            }
        }
        return notifications
    }

    private fun enforceMoonOccasionCap(notifications: List<PlannedNotification>): List<PlannedNotification> {
        val moonOccasionKinds = setOf(
            NotificationKind.MOON_DAY_EVE,
            NotificationKind.MOON_DAY_MORNING,
            NotificationKind.OCCASION
        )

        val result = mutableListOf<PlannedNotification>()
        val countByDate = mutableMapOf<LocalDate, Int>()

        val sortedByPriority = notifications.sortedWith(
            compareBy<PlannedNotification>({ it.at.date }, { priorityForCap(it.kind) }, { it.at }, { it.id })
        )

        for (n in sortedByPriority) {
            if (n.kind in moonOccasionKinds) {
                val date = n.at.date
                val count = countByDate[date] ?: 0
                if (count < 2) {
                    result.add(n)
                    countByDate[date] = count + 1
                }
            } else {
                result.add(n)
            }
        }
        return result
    }

    private fun priority(kind: NotificationKind): Int = when (kind) {
        NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING -> 0
        NotificationKind.PERSONAL_EVENT -> 1
        NotificationKind.OCCASION -> 2
        NotificationKind.MOON_DAY_EVE, NotificationKind.MOON_DAY_MORNING -> 3
    }

    private fun priorityForCap(kind: NotificationKind): Int = when (kind) {
        NotificationKind.OCCASION -> 0
        NotificationKind.MOON_DAY_EVE, NotificationKind.MOON_DAY_MORNING -> 1
        else -> 2
    }

    private fun applyBudget(
        notifications: List<PlannedNotification>,
        pendingBudget: Int,
        bellMarkCount: Int
    ): List<PlannedNotification> {
        val budget = maxOf(0, pendingBudget - bellMarkCount)
        if (budget <= 0) return emptyList()

        val anniversaryKinds = setOf(NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING)

        val anniversaryByDeceased = notifications
            .filter { it.kind in anniversaryKinds }
            .groupBy { (it.target as NotificationTarget.Memorial).deceasedId }

        val earliestByPerson = anniversaryByDeceased.mapValues { (_, list) ->
            list.minBy { it.at }
        }.entries.sortedBy { it.value.at }

        val placeholders = earliestByPerson.take(MAX_PEOPLE_WITH_PLACEHOLDER).map { it.value }

        val placeholderIds = placeholders.map { it.id }.toSet()
        val others = notifications.filter { it.id !in placeholderIds }
        val filled = placeholders.take(budget) + others.take(maxOf(0, budget - placeholders.size))

        return filled.sortedWith(compareBy({ it.at }, { priority(it.kind) }, { it.id }))
    }
}
