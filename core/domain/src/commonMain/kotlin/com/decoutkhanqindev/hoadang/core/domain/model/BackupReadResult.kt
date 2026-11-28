package com.decoutkhanqindev.hoadang.core.domain.model

sealed interface BackupReadResult {
    data class Valid(val summary: BackupSummary) : BackupReadResult

    data class NewerThanApp(val schemaVersion: Int) : BackupReadResult

    data object NotBackup : BackupReadResult
}
