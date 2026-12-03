package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform

import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toAnniversaryKindValue
import kotlinx.datetime.LocalDate

data class AnniversaryPreviewUiModel(
    val nextDate: LocalDate,
    val nextDateText: String,
    val kind: AnniversaryKindValue,
    val yearNumber: Int,
)

fun Anniversary.toAnniversaryPreviewUiModel(): AnniversaryPreviewUiModel = AnniversaryPreviewUiModel(
    nextDate = nextDate,
    nextDateText = "${weekdayName(nextDate)} ${solarDate(nextDate)}",
    kind = kind.toAnniversaryKindValue(),
    yearNumber = yearNumber,
)
