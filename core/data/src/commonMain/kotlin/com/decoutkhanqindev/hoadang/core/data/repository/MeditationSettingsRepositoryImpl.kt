package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

internal class MeditationSettingsRepositoryImpl(
    private val dataStoreManager: DataStoreManager,
) : MeditationSettingsRepository {
    override fun observeHasActiveSession(): Flow<Boolean> =
        dataStoreManager.meditation
            .filterNotNull()
            .map { it.activeSession != null }
            .distinctUntilChanged()
}
