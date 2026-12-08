package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

data class TypoReportUiModel(
    val code: String,
    val contentVersion: String,
    val excerpt: ReportExcerptUiModel?,
    val note: String,
) {
    val formUrl: String get() = "$FORM_URL?code=$code&version=$contentVersion"

    companion object {
        // TODO: set the typo report form URL once Khang provides it (flow-06 decision 3)
        const val FORM_URL = ""
        const val MAX_NOTE_LENGTH = 500
    }
}
