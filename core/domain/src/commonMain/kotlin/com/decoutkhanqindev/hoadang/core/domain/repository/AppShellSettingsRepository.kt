package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface AppShellSettingsRepository {
    fun observeAppShellSettings(): Flow<AppShellSettings>

    suspend fun hideReminderCardUntil(date: LocalDate)

    suspend fun completeOnboarding()

    suspend fun changeAnalyticsEnabled(isEnabled: Boolean)

    suspend fun recordBackupExport(date: LocalDate)
}
