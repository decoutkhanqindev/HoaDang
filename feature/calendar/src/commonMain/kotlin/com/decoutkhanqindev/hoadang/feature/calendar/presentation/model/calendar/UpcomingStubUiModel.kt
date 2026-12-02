package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number

enum class UpcomingStubKindValue { ANNIVERSARY, EVENT }

data class UpcomingStubUiModel(
    val kind: UpcomingStubKindValue,
    val targetId: Long,
    val date: LocalDate,
    val weekdayName: String,
    val day: Int,
    val month: Int,
    val relation: RelationValue?,
    val customRelation: String?,
    val title: String,
    val daysLeft: Int,
    val lunarDateText: String,
    val anniversaryKind: AnniversaryKindValue?,
)

fun UpcomingItem.toUpcomingStubUiModel(today: LocalDate, anniversaries: List<Anniversary>): UpcomingStubUiModel? {
    val id = targetId?.toLongOrNull() ?: return null
    val kindValue = when (kind) {
        UpcomingKind.ANNIVERSARY -> UpcomingStubKindValue.ANNIVERSARY
        UpcomingKind.EVENT -> UpcomingStubKindValue.EVENT
        else -> return null
    }
    val anniversary = anniversaries.firstOrNull { it.deceased.id == id && it.nextDate == date }
        .takeIf { kindValue == UpcomingStubKindValue.ANNIVERSARY }
    return UpcomingStubUiModel(
        kind = kindValue,
        targetId = id,
        date = date,
        weekdayName = weekdayName(date),
        day = date.day,
        month = date.month.number,
        relation = anniversary?.deceased?.relation?.toRelationValue(),
        customRelation = anniversary?.deceased?.customRelation,
        title = title,
        daysLeft = today.daysUntil(date),
        lunarDateText = subtitle,
        anniversaryKind = anniversary?.kind?.toAnniversaryKindValue(),
    )
}
