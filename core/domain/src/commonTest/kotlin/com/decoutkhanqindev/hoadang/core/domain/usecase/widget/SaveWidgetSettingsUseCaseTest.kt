package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FailingWidgetSettingsRepository : WidgetSettingsRepository {
    override suspend fun widgetSettings(): WidgetSettings = error("Not used")
    override fun observeWidgetSettings() = error("Not used")
    override suspend fun saveWidgetSettings(settings: WidgetSettings) {
        throw RuntimeException("Save failed")
    }
}

private class CountingWidgetUpdater : WidgetUpdater {
    var refreshCount = 0
    override suspend fun refresh() {
        refreshCount++
    }
}

class SaveWidgetSettingsUseCaseTest {
    @Test
    fun `save succeeds and refresh is called once`() = runTest {
        var savedSettings: WidgetSettings? = null
        val repository = object : WidgetSettingsRepository {
            override suspend fun widgetSettings(): WidgetSettings = error("Not used")
            override fun observeWidgetSettings() = error("Not used")
            override suspend fun saveWidgetSettings(settings: WidgetSettings) {
                savedSettings = settings
            }
        }
        val updater = CountingWidgetUpdater()
        val useCase = SaveWidgetSettingsUseCase(repository, updater)
        val settings = WidgetSettings(
            styles = mapOf("small" to WidgetStyle("glass", 0.6f, "system", "large", true)),
            wideMode = "hours",
            countdownTarget = "auto",
        )

        val result = useCase(settings)

        assertTrue(result.isSuccess)
        assertEquals(settings, savedSettings)
        assertEquals(1, updater.refreshCount)
    }

    @Test
    fun `repository fails and refresh is not called`() = runTest {
        val repository = FailingWidgetSettingsRepository()
        val updater = CountingWidgetUpdater()
        val useCase = SaveWidgetSettingsUseCase(repository, updater)
        val settings = WidgetSettings(emptyMap(), "hours", "auto")

        val result = useCase(settings)

        assertTrue(result.isFailure)
        assertEquals(0, updater.refreshCount)
    }
}
