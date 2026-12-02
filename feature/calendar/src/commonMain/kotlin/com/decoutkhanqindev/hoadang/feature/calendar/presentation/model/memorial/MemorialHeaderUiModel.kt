package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial

import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.solarDateWithWeekday
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toAnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toRelationValue

data class MemorialHeaderUiModel(
    val deceasedId: Long,
    val relation: RelationValue,
    val customRelation: String?,
    val fullName: String,
    val photo: ImageBitmap?,
    val deathLunarFull: String,
    val deathSolarYear: Int?,
    val kind: AnniversaryKindValue,
    val yearNumber: Int,
    val nextLunarText: String,
    val nextDateText: String,
    val daysLeft: Int,
    val reminderDays: Int,
    val reminderTime: String,
    val isEveningEnabled: Boolean,
    val eveningTime: String,
)

fun Anniversary.toMemorialHeaderUiModel(photo: ImageBitmap?): MemorialHeaderUiModel {
    val death = deceased.deathDate
    val reminder = deceased.reminder
    return MemorialHeaderUiModel(
        deceasedId = deceased.id,
        relation = deceased.relation.toRelationValue(),
        customRelation = deceased.customRelation,
        fullName = deceased.fullName,
        photo = photo,
        deathLunarFull = lunarFull(death, LunarCalendar.yearCanChi(death.year)),
        deathSolarYear = LunarCalendar.toSolar(death)?.year,
        kind = kind.toAnniversaryKindValue(),
        yearNumber = yearNumber,
        nextLunarText = lunarDateText(nextLunar.day, nextLunar.month, nextLunar.isLeapMonth),
        nextDateText = solarDateWithWeekday(nextDate),
        daysLeft = daysLeft,
        reminderDays = reminder.daysBefore,
        reminderTime = timeShort(reminder.time),
        isEveningEnabled = reminder.isEveningBeforeEnabled,
        eveningTime = timeShort(reminder.eveningTime),
    )
}
