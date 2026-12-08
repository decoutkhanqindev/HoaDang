package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state

sealed interface BackupIntent {
    data class ToggleIncludePhotos(val isEnabled: Boolean) : BackupIntent
    data object ExportBackup : BackupIntent
    data object PickBackupFile : BackupIntent
    data object ConfirmRestore : BackupIntent
    data object DismissRestore : BackupIntent
    data object NavigateBack : BackupIntent
}
