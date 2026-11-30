package com.decoutkhanqindev.hoadang.feature.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private class SlowPreferencesDataStore(initial: Preferences, private val delayMillis: Long) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)

        override val data: Flow<Preferences> = flow {
            delay(delayMillis)
            emitAll(state)
        }

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private fun prefs(isOnboardingDone: Boolean, hasActiveSession: Boolean): Preferences = mutablePreferencesOf(
        stringPreferencesKey("app_shell") to """{"isOnboardingDone":$isOnboardingDone}""",
        stringPreferencesKey("meditation") to if (hasActiveSession) {
            """{"activeSession":{"startedAt":"2026-11-30T10:00:00Z","plannedSeconds":1200}}"""
        } else {
            "{}"
        },
    )

    private fun splashTest(
        prefs: Preferences,
        dataDelayMillis: Long = 50,
        block: suspend TestScope.(SplashViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val manager = DataStoreManager(SlowPreferencesDataStore(prefs, dataDelayMillis), backgroundScope)
            block(SplashViewModel(manager))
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
    fun `first open goes to onboarding`() = splashTest(prefs(isOnboardingDone = false, hasActiveSession = false)) {
        assertEquals(SplashTarget.ONBOARDING, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `a later open goes to the main tabs`() = splashTest(prefs(isOnboardingDone = true, hasActiveSession = false)) {
        assertEquals(SplashTarget.MAIN, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `a running meditation reopens the meditation`() = splashTest(prefs(isOnboardingDone = true, hasActiveSession = true)) {
        assertEquals(SplashTarget.MEDITATION, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `onboarding comes before a running meditation`() = splashTest(prefs(isOnboardingDone = false, hasActiveSession = true)) {
        assertEquals(SplashTarget.ONBOARDING, targetAfterEntrance(it, 2_000))
    }

    @Test
    fun `the splash stays until the entrance animation ends`() = splashTest(prefs(isOnboardingDone = true, hasActiveSession = false)) {
        assertNull(targetAfter(it, 5_000))
    }

    @Test
    fun `fast data still waits 500 ms after the entrance animation`() = splashTest(prefs(isOnboardingDone = true, hasActiveSession = false)) {
        assertNull(targetAfter(it, 960))
        assertNull(targetAfterEntrance(it, SplashViewModel.HOLD_AFTER_ENTRANCE_MILLIS - 1))
        assertEquals(SplashTarget.MAIN, targetAfter(it, 1))
    }

    @Test
    fun `slow data stops waiting at 1_6 s and uses the defaults`() = splashTest(
        prefs = prefs(isOnboardingDone = true, hasActiveSession = false),
        dataDelayMillis = 3_000,
    ) {
        assertNull(targetAfterEntrance(it, SplashViewModel.MAX_WAIT_MILLIS - 1))
        assertEquals(SplashTarget.ONBOARDING, targetAfter(it, 1))
    }
}
