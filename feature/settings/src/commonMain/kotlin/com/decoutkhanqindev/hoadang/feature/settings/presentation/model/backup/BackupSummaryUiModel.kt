package com.decoutkhanqindev.hoadang.feature.settings.presentation.model.backup

import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary

data class BackupSummaryUiModel(
    val exportedDate: String,
    val deceasedCount: Int,
    val eventCount: Int,
)

fun BackupSummary.toUiModel() = BackupSummaryUiModel(
    exportedDate = solarDate(exportedAt),
    deceasedCount = deceasedCount,
    eventCount = eventCount,
)
