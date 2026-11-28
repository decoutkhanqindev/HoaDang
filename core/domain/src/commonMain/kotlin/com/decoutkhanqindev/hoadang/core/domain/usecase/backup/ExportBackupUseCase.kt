package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository

class ExportBackupUseCase(private val backupRepository: BackupRepository) {
    suspend operator fun invoke(includePhotos: Boolean): Result<BackupFile> =
        suspendRunCatching { backupRepository.export(includePhotos).getOrThrow() }
}
