package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer

data class PrayerHeaderUiModel(
    val prayerId: String,
    val title: String,
    val code: String,
    val categoryName: String,
    val whenToUse: String,
    val offerings: List<PrayerOfferingUiModel>,
    val contentVersion: String,
)

data class PrayerOfferingUiModel(
    val text: String,
    val note: String?,
)

fun Prayer.toHeaderUiModel(categoryName: String, contentVersion: String) = PrayerHeaderUiModel(
    prayerId = id,
    title = title,
    code = code,
    categoryName = categoryName,
    whenToUse = whenToUse,
    offerings = offerings.map { it.toUiModel() },
    contentVersion = contentVersion,
)

private fun OfferingItem.toUiModel() = PrayerOfferingUiModel(text = text, note = note?.takeIf { it.isNotBlank() })
