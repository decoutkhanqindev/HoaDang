package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

sealed interface DayItemUiModel {
    val key: String

    data class Memorial(val card: MemorialCardUiModel) : DayItemUiModel {
        override val key: String get() = "memorial:${card.deceasedId}"
    }

    data class Event(val card: EventCardUiModel) : DayItemUiModel {
        override val key: String get() = "event:${card.eventId}"
    }

    data class Occasion(val occasionId: String, val title: String, val lunarDateText: String) : DayItemUiModel {
        override val key: String get() = "occasion:$occasionId"
    }
}
