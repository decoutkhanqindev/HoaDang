package com.decoutkhanqindev.hoadang.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.data.repository.AppShellSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.MeditationSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.MindfulnessSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoriesTest {
    private class FakePreferencesDataStore(initial: Preferences) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)

        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    @Test
    fun `app shell maps practice interest and stores the hidden date`() = runTest {
        val manager = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("app_shell") to
                        """{"isOnboardingDone":true,"interest":"practice","reminderCardHiddenUntil":"2026-12-01"}""",
                ),
            ),
            backgroundScope,
        )
        val repository = AppShellSettingsRepositoryImpl(manager)

        assertEquals(
            AppShellSettings(
                isOnboardingDone = true,
                isPracticeFirst = true,
                reminderCardHiddenUntil = LocalDate(2026, 12, 1),
            ),
            repository.observeAppShellSettings().first(),
        )

        repository.hideReminderCardUntil(LocalDate(2027, 1, 7))

        assertEquals(
            AppShellSettings(
                isOnboardingDone = true,
                isPracticeFirst = true,
                reminderCardHiddenUntil = LocalDate(2027, 1, 7),
            ),
            repository.observeAppShellSettings().first(),
        )
    }

    @Test
    fun `another interest is not practice first and completing onboarding stores the flag`() = runTest {
        val manager = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(stringPreferencesKey("app_shell") to """{"interest":"both"}"""),
            ),
            backgroundScope,
        )
        val repository = AppShellSettingsRepositoryImpl(manager)

        assertEquals(
            AppShellSettings(isOnboardingDone = false, isPracticeFirst = false, reminderCardHiddenUntil = null),
            repository.observeAppShellSettings().first(),
        )

        repository.completeOnboarding()

        assertEquals(true, repository.observeAppShellSettings().first().isOnboardingDone)
    }

    @Test
    fun `an active meditation session is visible and an empty one is not`() = runTest {
        val withSession = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("meditation") to
                        """{"activeSession":{"startedAt":"2026-11-30T10:00:00Z","plannedSeconds":1200}}""",
                ),
            ),
            backgroundScope,
        )
        val withoutSession = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)

        assertEquals(true, MeditationSettingsRepositoryImpl(withSession).observeHasActiveSession().first())
        assertEquals(false, MeditationSettingsRepositoryImpl(withoutSession).observeHasActiveSession().first())
    }

    @Test
    fun `skipping mindfulness bells stores the date`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = MindfulnessSettingsRepositoryImpl(manager)

        repository.skipMindfulnessUntil(LocalDate(2026, 12, 2))

        assertEquals(LocalDate(2026, 12, 2), repository.mindfulnessSettings().skipUntil)
    }
}
