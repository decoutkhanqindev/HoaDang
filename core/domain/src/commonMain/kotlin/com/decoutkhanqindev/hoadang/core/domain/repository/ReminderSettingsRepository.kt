package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import kotlinx.coroutines.flow.Flow

interface ReminderSettingsRepository {
    suspend fun reminderSettings(): ReminderSettings

    fun observeReminderSettings(): Flow<ReminderSettings>

    suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean)

    suspend fun saveReminderSettings(settings: ReminderSettings)
}
