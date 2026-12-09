package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.backup.BackupSummaryUiModel

data class BackupState(
    val deceasedCount: Int = 0,
    val eventCount: Int = 0,
    val isIncludePhotos: Boolean = true,
    val isExporting: Boolean = false,
    val isRestoring: Boolean = false,
    val restoreSummary: BackupSummaryUiModel? = null,
    val isIos: Boolean = false,
) {
    val isBusy: Boolean
        get() = isExporting || isRestoring
}
