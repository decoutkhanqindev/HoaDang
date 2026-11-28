package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary

interface BackupRepository {
    suspend fun export(includePhotos: Boolean): Result<BackupFile>

    suspend fun readSummary(bytes: ByteArray): BackupReadResult

    suspend fun import(bytes: ByteArray): Result<BackupSummary>
}
