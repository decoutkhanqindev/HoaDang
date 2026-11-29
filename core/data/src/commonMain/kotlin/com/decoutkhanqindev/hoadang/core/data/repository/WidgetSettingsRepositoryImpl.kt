package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

internal class WidgetSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : WidgetSettingsRepository {
    override suspend fun widgetSettings(): WidgetSettings =
        dataStoreManager.widget.filterNotNull().first().toDomain()
}
