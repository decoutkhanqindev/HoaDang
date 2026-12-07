package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber

internal class MindfulnessSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : MindfulnessSettingsRepository {
    override suspend fun mindfulnessSettings(): MindfulnessSettings =
        dataStoreManager.meditation.filterNotNull().first().toDomain()

    override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> =
        dataStoreManager.meditation.filterNotNull().map { it.toDomain() }.distinctUntilChanged()

    override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) {
        dataStoreManager.updateMeditation {
            it.copy(
                isMindfulnessEnabled = settings.isEnabled,
                mindfulnessIntervalMinutes = settings.intervalMinutes,
                windowStart = settings.windowStart,
                windowEnd = settings.windowEnd,
                days = settings.days.map { day -> day.isoDayNumber }.toSet(),
                mindfulnessBellId = settings.bellId,
                skipUntil = settings.skipUntil,
            )
        }.join()
    }

    override suspend fun skipMindfulnessUntil(date: LocalDate) {
        dataStoreManager.updateMeditation { it.copy(skipUntil = date) }.join()
    }
}
