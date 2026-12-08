package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state

import org.jetbrains.compose.resources.StringResource

sealed interface BackupEffect {
    data class ShowMessage(val message: StringResource) : BackupEffect
    data class NavigateBack(val message: StringResource? = null) : BackupEffect
}
