package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state

import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.reminder.OccasionToggleUiModel
import kotlinx.datetime.LocalTime

data class FestivalRemindersState(
    val isAllEnabled: Boolean = true,
    val enabledCount: Int = 0,
    val totalCount: Int = 0,
    val items: List<OccasionToggleUiModel> = emptyList(),
    val daysBefore: List<Int> = emptyList(),
    val time: LocalTime = LocalTime(9, 0),
)
