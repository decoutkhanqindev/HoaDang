package com.decoutkhanqindev.hoadang.feature.onboarding

import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveLaunchStateUseCase
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private class FakeAppShellSettingsRepository(
        settings: AppShellSettings,
        private val delayMillis: Long,
    ) : AppShellSettingsRepository {
        private val state = MutableStateFlow(settings)

        override fun observeAppShellSettings(): Flow<AppShellSettings> = flow {
            delay(delayMillis)
            emitAll(state)
        }

        override suspend fun hideReminderCardUntil(date: LocalDate) {
            state.value = state.value.copy(reminderCardHiddenUntil = date)
        }

        override suspend fun completeOnboarding() {
            state.value = state.value.copy(isOnboardingDone = true)
        }

        override suspend fun changeAnalyticsEnabled(isEnabled: Boolean) {
            state.value = state.value.copy(isAnalyticsEnabled = isEnabled)
        }

        override suspend fun recordBackupExport(date: LocalDate) {
            state.value = state.value.copy(lastExportedAt = date)
        }
    }

    private class FakeMeditationSettingsRepository(
        private val hasActiveSession: Boolean,
        private val delayMillis: Long,
    ) : MeditationSettingsRepository {
        private val state = MutableStateFlow(hasActiveSession)

        override fun observeHasActiveSession(): Flow<Boolean> = flow {
            delay(delayMillis)
            emitAll(state)
        }

        override fun observeMeditationSettings(): Flow<MeditationSettings> = emptyFlow()

        override suspend fun saveMeditationSettings(settings: MeditationSettings) = Unit

        override suspend fun activeSession(): MeditationSession? = null

        override suspend fun saveActiveSession(session: MeditationSession?) = Unit
    }

    private fun splashTest(
        isOnboardingDone: Boolean,
        hasActiveSession: Boolean,
        dataDelayMillis: Long = 50,
        block: suspend TestScope.(SplashViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val launchState = ObserveLaunchStateUseCase(
                FakeAppShellSettingsRepository(
                    AppShellSettings(
                        isOnboardingDone = isOnboardingDone,
                        isPracticeFirst = false,
                        reminderCardHiddenUntil = null,
                        isAnalyticsEnabled = true,
                        lastExportedAt = null,
                    ),
                    dataDelayMillis,
                ),
                FakeMeditationSettingsRepository(hasActiveSession, dataDelayMillis),
            )
            block(SplashViewModel(launchState))
        } finally {
            Dispatchers.resetMain()
        }
    }

    private suspend fun TestScope.targetAfter(viewModel: SplashViewModel, millis: Long): SplashTarget? {
        advanceTimeBy(millis)
        runCurrent()
        return viewModel.state.value.target
    }

    private suspend fun TestScope.targetAfterEntrance(viewModel: SplashViewModel, millis: Long): SplashTarget? {
        viewModel.onIntent(SplashIntent.EntranceShown)
        return targetAfter(viewModel, millis)
    }

    @Test
    fun `first open goes to onboarding`() = splashTest(isOnboardingDone = false, hasActiveSession = false) {
        assertEquals(SplashTarget.ONBOARDING, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `a later open goes to the main tabs`() = splashTest(isOnboardingDone = true, hasActiveSession = false) {
        assertEquals(SplashTarget.MAIN, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `a running meditation reopens the meditation`() = splashTest(isOnboardingDone = true, hasActiveSession = true) {
        assertEquals(SplashTarget.MEDITATION, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `onboarding comes before a running meditation`() = splashTest(isOnboardingDone = false, hasActiveSession = true) {
        assertEquals(SplashTarget.ONBOARDING, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `the splash stays until the entrance animation ends`() = splashTest(isOnboardingDone = true, hasActiveSession = false) {
        assertNull(targetAfter(it, 5_000))
    }

    @Test
    fun `fast data still waits 500 ms after the entrance animation`() = splashTest(isOnboardingDone = true, hasActiveSession = false) {
        assertNull(targetAfter(it, 960))
        assertNull(targetAfterEntrance(it, SplashViewModel.HOLD_AFTER_ENTRANCE_MILLIS - 1))
        assertEquals(SplashTarget.MAIN, targetAfter(it, 1))
    }

    @Test
    fun `slow data stops waiting at 1_6 s and uses the defaults`() = splashTest(
        isOnboardingDone = true,
        hasActiveSession = false,
        dataDelayMillis = 3_000,
    ) {
        assertNull(targetAfterEntrance(it, SplashViewModel.MAX_WAIT_MILLIS - 1))
        assertEquals(SplashTarget.ONBOARDING, targetAfter(it, 1))
    }

    @Test
    fun `data that lands after the wait but before the hold ends is still used`() = splashTest(
        isOnboardingDone = true,
        hasActiveSession = false,
        dataDelayMillis = 1_800,
    ) {
        assertNull(targetAfter(it, 1_500))
        assertNull(targetAfterEntrance(it, SplashViewModel.HOLD_AFTER_ENTRANCE_MILLIS - 1))
        assertEquals(SplashTarget.MAIN, targetAfter(it, 1))
    }
}
