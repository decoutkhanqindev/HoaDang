package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

data class RecentPrayerUiModel(
    val prayerId: String,
    val title: String,
    val categoryName: String,
    val readDate: LocalDate,
    val readDaysAgo: Int,
)

fun RecentPrayer.toUiModel(categoryNames: Map<String, String>, today: LocalDate, timeZone: TimeZone): RecentPrayerUiModel {
    val readDate = lastOpenedAt.toLocalDateTime(timeZone).date
    return RecentPrayerUiModel(
        prayerId = prayer.id,
        title = prayer.title,
        categoryName = categoryNames[prayer.categoryId].orEmpty(),
        readDate = readDate,
        readDaysAgo = readDate.daysUntil(today).coerceAtLeast(0),
    )
}
