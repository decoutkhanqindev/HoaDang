package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class SaveWidgetSettingsUseCase(
    private val widgetSettingsRepository: WidgetSettingsRepository,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(settings: WidgetSettings): Result<Unit> = suspendRunCatching {
        widgetSettingsRepository.saveWidgetSettings(settings)
        widgetUpdater.refresh()
    }
}
