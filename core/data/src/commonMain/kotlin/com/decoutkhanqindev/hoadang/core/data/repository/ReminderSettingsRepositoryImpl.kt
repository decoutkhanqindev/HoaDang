package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

internal class ReminderSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : ReminderSettingsRepository {
    override suspend fun reminderSettings(): ReminderSettings =
        dataStoreManager.notification.filterNotNull().first().toDomain()
}
