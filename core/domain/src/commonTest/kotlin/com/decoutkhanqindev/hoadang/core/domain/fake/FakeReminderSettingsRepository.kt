package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository

class FakeReminderSettingsRepository(private val settings: ReminderSettings) : ReminderSettingsRepository {
    override suspend fun reminderSettings(): ReminderSettings = settings
}
