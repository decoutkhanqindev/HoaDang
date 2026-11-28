package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository

class ReadBackupSummaryUseCase(private val backupRepository: BackupRepository) {
    suspend operator fun invoke(bytes: ByteArray): Result<BackupReadResult> =
        suspendRunCatching { backupRepository.readSummary(bytes) }
}
