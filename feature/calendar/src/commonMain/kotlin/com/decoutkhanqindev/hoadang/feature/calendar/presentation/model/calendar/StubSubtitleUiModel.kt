package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

sealed interface StubSubtitleUiModel {
    data class Tomorrow(val text: String) : StubSubtitleUiModel

    data class SolarTerm(val name: String) : StubSubtitleUiModel

    data class DaysFromToday(val days: Int, val solarTermName: String) : StubSubtitleUiModel
}
