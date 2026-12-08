package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

internal class AppShellSettingsRepositoryImpl(
    private val dataStoreManager: DataStoreManager,
) : AppShellSettingsRepository {
    override fun observeAppShellSettings(): Flow<AppShellSettings> =
        dataStoreManager.appShell
            .filterNotNull()
            .map { it.toDomain() }
            .distinctUntilChanged()

    override suspend fun hideReminderCardUntil(date: LocalDate) {
        dataStoreManager.updateAppShell { it.copy(reminderCardHiddenUntil = date) }.join()
    }

    override suspend fun completeOnboarding() {
        dataStoreManager.updateAppShell { it.copy(isOnboardingDone = true) }.join()
    }

    override suspend fun changeAnalyticsEnabled(isEnabled: Boolean) {
        dataStoreManager.updateAppShell { it.copy(isAnalyticsEnabled = isEnabled) }.join()
    }

    override suspend fun recordBackupExport(date: LocalDate) {
        dataStoreManager.updateAppShell { it.copy(lastExportedAt = date) }.join()
    }
}
