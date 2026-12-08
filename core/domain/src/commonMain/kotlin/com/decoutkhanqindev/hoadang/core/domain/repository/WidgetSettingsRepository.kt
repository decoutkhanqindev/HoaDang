package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import kotlinx.coroutines.flow.Flow

interface WidgetSettingsRepository {
    suspend fun widgetSettings(): WidgetSettings
    fun observeWidgetSettings(): Flow<WidgetSettings>
    suspend fun saveWidgetSettings(settings: WidgetSettings)
}
