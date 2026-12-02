package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayMonth
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary

data class MemorialCardUiModel(
    val deceasedId: Long,
    val fullName: String,
    val relation: RelationValue,
    val customRelation: String?,
    val photo: ImageBitmap?,
    val lunarDayMonth: String,
    val lunarDateText: String,
    val weekdayName: String,
    val dayMonth: String,
    val dayMonthName: String,
    val daysLeft: Int,
    val kind: AnniversaryKindValue,
    val yearNumber: Int,
)

fun Anniversary.toMemorialCardUiModel(photo: ImageBitmap?): MemorialCardUiModel = MemorialCardUiModel(
    deceasedId = deceased.id,
    fullName = deceased.fullName,
    relation = deceased.relation.toRelationValue(),
    customRelation = deceased.customRelation,
    photo = photo,
    lunarDayMonth = lunarDayMonth(nextLunar.day, nextLunar.month, nextLunar.isLeapMonth),
    lunarDateText = lunarDateText(nextLunar.day, nextLunar.month, nextLunar.isLeapMonth),
    weekdayName = weekdayName(nextDate),
    dayMonth = dayMonth(nextDate),
    dayMonthName = dayMonthName(nextDate),
    daysLeft = daysLeft,
    kind = kind.toAnniversaryKindValue(),
    yearNumber = yearNumber,
)
