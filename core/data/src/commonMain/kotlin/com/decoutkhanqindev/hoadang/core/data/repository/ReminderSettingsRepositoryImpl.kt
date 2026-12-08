package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class ReminderSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : ReminderSettingsRepository {
    override suspend fun reminderSettings(): ReminderSettings =
        dataStoreManager.notification.filterNotNull().first().toDomain()

    override fun observeReminderSettings(): Flow<ReminderSettings> =
        dataStoreManager.notification.filterNotNull().map { it.toDomain() }

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) {
        dataStoreManager.updateNotification { it.copy(occasionEnabled = it.occasionEnabled + (occasionId to isEnabled)) }.join()
    }

    override suspend fun saveReminderSettings(settings: ReminderSettings) {
        dataStoreManager.updateNotification {
            it.copy(
                isMoonDaysEnabled = settings.isMoonDaysEnabled,
                moonDayTime = settings.moonDayTime,
                isMoonDayMorningEnabled = settings.isMoonDayMorningEnabled,
                isOccasionsEnabled = settings.isOccasionsEnabled,
                occasionEnabled = settings.occasionEnabled,
                occasionDaysBefore = settings.occasionDaysBefore,
                occasionTime = settings.occasionTime,
                isAnniversariesEnabled = settings.isAnniversariesEnabled,
            )
        }.join()
    }
}
