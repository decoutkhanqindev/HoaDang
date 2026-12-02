package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem

data class EventCardUiModel(
    val eventId: Long,
    val title: String,
    val lunarDateText: String,
)

fun UpcomingItem.toEventCardUiModel(): EventCardUiModel? {
    val eventId = targetId?.toLongOrNull() ?: return null
    return EventCardUiModel(eventId = eventId, title = title, lunarDateText = subtitle)
}
