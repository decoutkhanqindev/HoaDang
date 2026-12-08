package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state

sealed interface AboutIntent {
    data object OpenPrivacyPolicy : AboutIntent
    data object OpenFeedbackEmail : AboutIntent
    data object OpenStorePage : AboutIntent
    data object ShowLicenses : AboutIntent
    data object DismissLicenses : AboutIntent
    data object NavigateBack : AboutIntent
}
