package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import kotlinx.datetime.LocalDate

class RecordBackupExportUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
) {
    suspend operator fun invoke(date: LocalDate): Result<Unit> = suspendRunCatching {
        appShellSettingsRepository.recordBackupExport(date)
    }
}
