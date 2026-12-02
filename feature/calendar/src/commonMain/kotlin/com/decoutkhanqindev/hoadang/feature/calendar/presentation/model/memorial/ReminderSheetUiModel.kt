package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

data class ReminderSheetUiModel(
    val isVisible: Boolean = false,
    val daysBefore: Int = 7,
    val minuteOfDay: Int = 540,
    val isEveningEnabled: Boolean? = true,
    val eveningMinuteOfDay: Int = 1080,
    val nextDate: LocalDate? = null,
    val today: LocalDate? = null,
)

val ReminderSheetUiModel.remindDate: LocalDate?
    get() = nextDate?.minus(daysBefore, DateTimeUnit.DAY)?.takeUnless { today != null && it < today }

val ReminderSheetUiModel.eveningDate: LocalDate?
    get() = nextDate?.minus(1, DateTimeUnit.DAY)?.takeUnless { today != null && it < today }
