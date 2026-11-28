package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository

class FakeWidgetSettingsRepository(private val settings: WidgetSettings) : WidgetSettingsRepository {
    override suspend fun widgetSettings(): WidgetSettings = settings
}
