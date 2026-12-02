package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials

import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInstance
import kotlinx.datetime.number

data class EventStubUiModel(
    val eventId: Long,
    val title: String,
    val weekdayName: String,
    val day: Int,
    val month: Int,
    val isLunar: Boolean,
    val dateText: String,
    val daysLeft: Int,
    val isPast: Boolean,
)

fun PersonalEventInstance.toEventStubUiModel(): EventStubUiModel {
    val lunar = (event.date as? EventDate.Lunar)?.date
    return EventStubUiModel(
        eventId = event.id,
        title = event.title,
        weekdayName = weekdayName(nextDate),
        day = nextDate.day,
        month = nextDate.month.number,
        isLunar = lunar != null,
        dateText = lunar?.let { lunarDateText(it.day, it.month, it.isLeapMonth) } ?: dayMonth(nextDate),
        daysLeft = daysLeft,
        isPast = isPast,
    )
}
