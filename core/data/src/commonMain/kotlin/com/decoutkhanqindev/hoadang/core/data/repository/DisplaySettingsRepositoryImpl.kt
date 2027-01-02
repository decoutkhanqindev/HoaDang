package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

internal class DisplaySettingsRepositoryImpl(
    private val dataStoreManager: DataStoreManager,
) : DisplaySettingsRepository {
    override fun observeDisplaySettings(): Flow<DisplaySettings> =
        combine(dataStoreManager.display.filterNotNull(), dataStoreManager.appShell.filterNotNull()) { display, appShell ->
            DisplaySettings(
                fontLevel = display.fontLevel,
                interest = appShell.interest,
                isHapticEnabled = display.isHapticEnabled,
            )
        }.distinctUntilChanged()

    override suspend fun saveDisplaySettings(settings: DisplaySettings) {
        dataStoreManager.updateDisplay { it.copy(fontLevel = settings.fontLevel, isHapticEnabled = settings.isHapticEnabled) }.join()
        dataStoreManager.updateAppShell { it.copy(interest = settings.interest) }.join()
    }
}
