package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import kotlinx.coroutines.flow.Flow

interface DevoteeSettingsRepository {
    fun observeDevoteeInfo(): Flow<DevoteeInfo>

    suspend fun saveDevoteeInfo(info: DevoteeInfo)
}
