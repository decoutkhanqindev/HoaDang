package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

internal class DevoteeSettingsRepositoryImpl(
    private val dataStoreManager: DataStoreManager,
) : DevoteeSettingsRepository {
    override fun observeDevoteeInfo(): Flow<DevoteeInfo> =
        dataStoreManager.devotee
            .filterNotNull()
            .map { DevoteeInfo(fullName = it.fullName.trim(), address = it.address.trim()) }
            .distinctUntilChanged()

    override suspend fun saveDevoteeInfo(info: DevoteeInfo) {
        dataStoreManager.updateDevotee { it.copy(fullName = info.fullName, address = info.address) }.join()
    }
}
