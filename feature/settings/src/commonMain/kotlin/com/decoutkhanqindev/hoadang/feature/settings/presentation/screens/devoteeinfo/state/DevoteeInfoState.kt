package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state

data class DevoteeInfoState(
    val fullName: String = "",
    val address: String = "",
    val previewBeforeName: String? = null,
    val previewBetween: String = "",
    val previewAfterAddress: String = "",
    val hasChanges: Boolean = false,
    val isSaving: Boolean = false,
    val showDiscardConfirm: Boolean = false,
)
