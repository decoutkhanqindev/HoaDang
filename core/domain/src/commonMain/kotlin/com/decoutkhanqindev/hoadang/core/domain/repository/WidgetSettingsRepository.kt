package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings

interface WidgetSettingsRepository {
    suspend fun widgetSettings(): WidgetSettings
}
