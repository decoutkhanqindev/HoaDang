package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toMeditationSettings
import com.decoutkhanqindev.hoadang.core.data.mapper.toPrefs
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class MeditationSettingsRepositoryImpl(
    private val dataStoreManager: DataStoreManager,
) : MeditationSettingsRepository {
    override fun observeHasActiveSession(): Flow<Boolean> =
        dataStoreManager.meditation
            .filterNotNull()
            .map { it.activeSession != null }
            .distinctUntilChanged()

    override fun observeMeditationSettings(): Flow<MeditationSettings> =
        dataStoreManager.meditation
            .filterNotNull()
            .map { it.toMeditationSettings() }
            .distinctUntilChanged()

    override suspend fun saveMeditationSettings(settings: MeditationSettings) {
        dataStoreManager.updateMeditation {
            it.copy(
                durationMinutes = settings.durationMinutes,
                startBellId = settings.startBellId,
                isIntervalBellEnabled = settings.isIntervalEnabled,
                intervalBellMinutes = settings.intervalMinutes,
                intervalBellId = settings.intervalBellId,
                endBellId = settings.endBellId,
                isPrepareEnabled = settings.isPrepareEnabled,
            )
        }.join()
    }

    override suspend fun activeSession(): MeditationSession? =
        dataStoreManager.meditation.filterNotNull().first().activeSession?.toDomain()

    override suspend fun saveActiveSession(session: MeditationSession?) {
        dataStoreManager.updateMeditation { it.copy(activeSession = session?.toPrefs()) }.join()
    }
}
