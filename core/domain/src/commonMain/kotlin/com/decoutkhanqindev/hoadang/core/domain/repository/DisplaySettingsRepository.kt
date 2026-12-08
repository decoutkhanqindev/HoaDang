package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import kotlinx.coroutines.flow.Flow

interface DisplaySettingsRepository {
    fun observeDisplaySettings(): Flow<DisplaySettings>

    suspend fun saveDisplaySettings(settings: DisplaySettings)
}
