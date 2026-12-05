package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel
import org.jetbrains.compose.resources.StringResource

sealed interface PrayerEffect {
    sealed interface Fill : PrayerEffect {
        data object NavigateToDevoteeInfo : Fill
    }

    sealed interface More : PrayerEffect {
        data class SharePrayerText(
            val title: String,
            val paragraphs: List<PrayerParagraphUiModel>,
            val relationLabel: StringResource?,
        ) : More

        data class OpenReportEmail(val report: TypoReportUiModel) : More

        data class OpenReportForm(val url: String) : More
    }

    data class ShowMessage(val message: StringResource) : PrayerEffect

    data class NavigateBack(val isMissing: Boolean) : PrayerEffect
}
