package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state

sealed interface DevoteeInfoIntent {
    data class ChangeFullName(val value: String) : DevoteeInfoIntent
    data class ChangeAddress(val value: String) : DevoteeInfoIntent
    data object SaveDevoteeInfo : DevoteeInfoIntent
    data object ConfirmDiscard : DevoteeInfoIntent
    data object DismissDiscard : DevoteeInfoIntent
    data object NavigateBack : DevoteeInfoIntent
}
