package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state

import org.jetbrains.compose.resources.StringResource

sealed interface ContentInfoEffect {
    data class ShowMessage(val message: StringResource) : ContentInfoEffect
    data class ShowUpdatedMessage(val contentVersion: String) : ContentInfoEffect
    data object NavigateBack : ContentInfoEffect
}
