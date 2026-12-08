package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RecordBackupExportUseCaseTest {
    private val settings = MutableStateFlow(AppShellSettings(
        isOnboardingDone = true,
        isPracticeFirst = false,
        reminderCardHiddenUntil = null,
        isAnalyticsEnabled = true,
        lastExportedAt = null,
    ))
    private val repository = object : AppShellSettingsRepository {
        override fun observeAppShellSettings() = settings
        override suspend fun hideReminderCardUntil(date: LocalDate) {}
        override suspend fun completeOnboarding() {}
        override suspend fun changeAnalyticsEnabled(isEnabled: Boolean) {}
        override suspend fun recordBackupExport(date: LocalDate) {
            settings.value = settings.value.copy(lastExportedAt = date)
        }
    }
    private val useCase = RecordBackupExportUseCase(repository)

    @Test
    fun `records export date`() = runTest {
        val date = LocalDate(2026, 12, 15)

        val result = useCase(date)

        assertTrue(result.isSuccess)
        assertEquals(date, settings.value.lastExportedAt)
    }

    @Test
    fun `overwrites previous export date`() = runTest {
        settings.value = settings.value.copy(lastExportedAt = LocalDate(2026, 12, 10))

        val newDate = LocalDate(2026, 12, 20)
        val result = useCase(newDate)

        assertTrue(result.isSuccess)
        assertEquals(newDate, settings.value.lastExportedAt)
    }
}
