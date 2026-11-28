package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings

interface ReminderSettingsRepository {
    suspend fun reminderSettings(): ReminderSettings
}
