package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import kotlinx.coroutines.flow.Flow

interface ReaderSettingsRepository {
    fun observeReaderSettings(): Flow<ReaderSettings>

    suspend fun saveReaderSettings(settings: ReaderSettings)
}
