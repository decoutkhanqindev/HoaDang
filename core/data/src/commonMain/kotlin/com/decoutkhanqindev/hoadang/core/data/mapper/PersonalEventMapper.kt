package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

private const val CALENDAR_TYPE_SOLAR = "solar"
private const val CALENDAR_TYPE_LUNAR = "lunar"

internal fun PersonalEventEntity.toDomain(): PersonalEvent = PersonalEvent(
    id = id,
    title = title,
    date = if (calendarType == CALENDAR_TYPE_LUNAR) {
        EventDate.Lunar(LunarDate(day = day, month = month, year = year, isLeapMonth = isLeap))
    } else {
        EventDate.Solar(LocalDate(year, month, day))
    },
    isYearly = isYearly,
    reminder = EventReminder(daysBefore = remindDaysBefore, time = remindMinuteOfDay.toLocalTime()),
)

internal fun PersonalEvent.toEntity(createdAtMillis: Long): PersonalEventEntity = when (val date = date) {
    is EventDate.Solar -> toEntity(
        calendarType = CALENDAR_TYPE_SOLAR,
        day = date.date.day,
        month = date.date.month.number,
        year = date.date.year,
        isLeap = false,
        createdAtMillis = createdAtMillis,
    )
    is EventDate.Lunar -> toEntity(
        calendarType = CALENDAR_TYPE_LUNAR,
        day = date.date.day,
        month = date.date.month,
        year = date.date.year,
        isLeap = date.date.isLeapMonth,
        createdAtMillis = createdAtMillis,
    )
}

private fun PersonalEvent.toEntity(
    calendarType: String,
    day: Int,
    month: Int,
    year: Int,
    isLeap: Boolean,
    createdAtMillis: Long,
): PersonalEventEntity = PersonalEventEntity(
    id = id,
    title = title,
    calendarType = calendarType,
    day = day,
    month = month,
    year = year,
    isLeap = isLeap,
    isYearly = isYearly,
    remindDaysBefore = reminder.daysBefore,
    remindMinuteOfDay = reminder.time.toMinuteOfDay(),
    createdAtMillis = createdAtMillis,
)
