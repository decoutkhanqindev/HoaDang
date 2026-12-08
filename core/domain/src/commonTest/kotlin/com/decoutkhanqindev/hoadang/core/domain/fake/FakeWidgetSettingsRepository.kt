package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeWidgetSettingsRepository(private val settings: WidgetSettings) : WidgetSettingsRepository {
    override suspend fun widgetSettings(): WidgetSettings = settings
    override fun observeWidgetSettings(): Flow<WidgetSettings> = flowOf(settings)
    override suspend fun saveWidgetSettings(settings: WidgetSettings) = Unit
}
