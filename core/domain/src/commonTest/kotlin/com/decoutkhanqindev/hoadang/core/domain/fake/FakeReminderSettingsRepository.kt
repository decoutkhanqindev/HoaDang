package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeReminderSettingsRepository(private val settings: ReminderSettings) : ReminderSettingsRepository {
    override suspend fun reminderSettings(): ReminderSettings = settings

    override fun observeReminderSettings(): Flow<ReminderSettings> = flowOf(settings)
}
