package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel

sealed interface ReaderEffect {
    sealed interface More : ReaderEffect {
        data class ShareCurrentParagraph(val title: String, val paragraph: String) : More

        data class OpenReportEmail(val report: TypoReportUiModel) : More

        data class OpenReportForm(val url: String) : More

        data class ShowMessage(val message: Message) : More

        enum class Message { NO_EMAIL_APP, FORM_UNAVAILABLE }
    }

    data class NavigateBack(val isMissing: Boolean) : ReaderEffect
}
