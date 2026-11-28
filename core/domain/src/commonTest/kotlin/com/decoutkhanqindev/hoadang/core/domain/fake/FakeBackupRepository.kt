package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository

class FakeBackupRepository(
    private val exportResult: Result<BackupFile> = Result.failure(IllegalStateException("export")),
    private val readResult: BackupReadResult = BackupReadResult.NotBackup,
    private val importResult: Result<BackupSummary> = Result.failure(IllegalStateException("import")),
) : BackupRepository {
    override suspend fun export(includePhotos: Boolean): Result<BackupFile> = exportResult

    override suspend fun readSummary(bytes: ByteArray): BackupReadResult = readResult

    override suspend fun import(bytes: ByteArray): Result<BackupSummary> = importResult
}
