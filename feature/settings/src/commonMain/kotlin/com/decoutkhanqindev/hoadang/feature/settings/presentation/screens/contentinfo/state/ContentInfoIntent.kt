package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state

sealed interface ContentInfoIntent {
    data object CheckContentUpdate : ContentInfoIntent
    data object NavigateBack : ContentInfoIntent
}
