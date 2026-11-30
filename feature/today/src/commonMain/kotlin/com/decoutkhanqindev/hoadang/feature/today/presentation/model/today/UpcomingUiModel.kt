package com.decoutkhanqindev.hoadang.feature.today.presentation.model.today

import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number

data class UpcomingUiModel(
    val kind: UpcomingKindValue,
    val date: LocalDate,
    val targetId: String?,
    val weekday: String,
    val day: Int,
    val month: Int,
    val name: String,
    val lunarText: String,
    val daysLeft: Int,
    val reminderTime: String?,
) {
    val key: String get() = "${kind.name}:$date:$targetId"
}

fun UpcomingItem.toUiModel(today: LocalDate, moonReminderTime: String?): UpcomingUiModel {
    val kindValue = kind.toUiValue()
    val daysLeft = today.daysUntil(date)
    return UpcomingUiModel(
        kind = kindValue,
        date = date,
        targetId = targetId,
        weekday = weekdayName(date),
        day = date.day,
        month = date.month.number,
        name = title,
        lunarText = subtitle,
        daysLeft = daysLeft,
        reminderTime = moonReminderTime?.takeIf { kindValue.isMoonDay && daysLeft >= 1 },
    )
}

private fun UpcomingKind.toUiValue(): UpcomingKindValue = when (this) {
    UpcomingKind.MUNG1 -> UpcomingKindValue.MUNG1
    UpcomingKind.RAM -> UpcomingKindValue.RAM
    UpcomingKind.OCCASION -> UpcomingKindValue.OCCASION
    UpcomingKind.ANNIVERSARY -> UpcomingKindValue.ANNIVERSARY
    UpcomingKind.EVENT -> UpcomingKindValue.EVENT
}
