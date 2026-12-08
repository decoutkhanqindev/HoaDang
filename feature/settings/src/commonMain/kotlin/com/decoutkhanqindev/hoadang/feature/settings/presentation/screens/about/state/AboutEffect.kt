package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state

import org.jetbrains.compose.resources.StringResource

sealed interface AboutEffect {
    data class OpenUrl(val url: String) : AboutEffect
    data class OpenFeedbackEmail(
        val to: String,
        val versionName: String,
        val versionCode: String,
        val contentVersion: String,
        val osVersion: String,
    ) : AboutEffect
    data class ShowMessage(val message: StringResource) : AboutEffect
    data object NavigateBack : AboutEffect
}
