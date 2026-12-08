package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeReminderSettingsRepository(settings: ReminderSettings) : ReminderSettingsRepository {
    private val state = MutableStateFlow(settings)

    override suspend fun reminderSettings(): ReminderSettings = state.value

    override fun observeReminderSettings(): Flow<ReminderSettings> = state

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) {
        state.value = state.value.copy(occasionEnabled = state.value.occasionEnabled + (occasionId to isEnabled))
    }

    override suspend fun saveReminderSettings(settings: ReminderSettings) {
        state.value = settings
    }
}
