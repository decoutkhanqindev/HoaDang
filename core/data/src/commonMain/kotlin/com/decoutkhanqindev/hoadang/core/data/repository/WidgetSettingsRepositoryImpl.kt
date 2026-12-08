package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toPrefs
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

internal class WidgetSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : WidgetSettingsRepository {
    override suspend fun widgetSettings(): WidgetSettings =
        dataStoreManager.currentWidget().toDomain()

    override fun observeWidgetSettings(): Flow<WidgetSettings> =
        dataStoreManager.widget.filterNotNull().map { it.toDomain() }

    override suspend fun saveWidgetSettings(settings: WidgetSettings) {
        dataStoreManager.updateWidget { settings.toPrefs() }.join()
    }
}
