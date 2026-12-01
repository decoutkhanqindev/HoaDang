package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveReminderSettingsUseCase(
    private val reminderSettingsRepository: ReminderSettingsRepository,
) {
    operator fun invoke(): Flow<ReminderSettings> = reminderSettingsRepository.observeReminderSettings()
}
