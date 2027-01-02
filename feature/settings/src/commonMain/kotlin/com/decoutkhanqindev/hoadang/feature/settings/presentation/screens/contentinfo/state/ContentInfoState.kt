package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state

data class ContentInfoState(
    val contentVersion: String = "",
    val updatedDate: String = "",
    val hasUpdateSource: Boolean = false,
    val isChecking: Boolean = false,
)
