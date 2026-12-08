package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveWidgetSettingsUseCase(
    private val widgetSettingsRepository: WidgetSettingsRepository,
) {
    operator fun invoke(): Flow<WidgetSettings> = widgetSettingsRepository.observeWidgetSettings()
}
