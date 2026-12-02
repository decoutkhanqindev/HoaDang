package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

internal class MindfulnessSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : MindfulnessSettingsRepository {
    override suspend fun mindfulnessSettings(): MindfulnessSettings =
        dataStoreManager.meditation.filterNotNull().first().toDomain()

    override suspend fun skipMindfulnessUntil(date: LocalDate) {
        dataStoreManager.updateMeditation { it.copy(skipUntil = date) }.join()
    }
}
