package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class ImportBackupUseCase(
    private val backupRepository: BackupRepository,
    private val reminderScheduler: ReminderScheduler,
    private val bellScheduler: BellScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(bytes: ByteArray): Result<BackupSummary> = suspendRunCatching {
        val summary = backupRepository.import(bytes).getOrThrow()
        reminderScheduler.reschedule()
        bellScheduler.reschedule()
        widgetUpdater.refresh()
        summary
    }
}
