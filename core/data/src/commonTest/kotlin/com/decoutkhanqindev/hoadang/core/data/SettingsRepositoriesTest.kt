package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.data.repository.DisplaySettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PracticeSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReaderSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.data.repository.AppShellSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.DevoteeSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.data.repository.MeditationSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.MindfulnessSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReminderSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.WidgetSettingsRepositoryImpl
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
                isAnalyticsEnabled = true,
                lastExportedAt = null,
            ),
            repository.observeAppShellSettings().first(),
        )

        repository.hideReminderCardUntil(LocalDate(2027, 1, 7))

        assertEquals(
            AppShellSettings(
                isOnboardingDone = true,
                isPracticeFirst = true,
                reminderCardHiddenUntil = LocalDate(2027, 1, 7),
                isAnalyticsEnabled = true,
                lastExportedAt = null,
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
            AppShellSettings(
                isOnboardingDone = false,
                isPracticeFirst = false,
                reminderCardHiddenUntil = null,
                isAnalyticsEnabled = true,
                lastExportedAt = null,
            ),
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

    @Test
    fun `practice settings read the defaults and store each group`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = PracticeSettingsRepositoryImpl(manager)
        val initial = repository.observePracticeSettings().first()

        assertEquals("mo", initial.instrument.instrument)
        assertEquals(108, initial.instrument.goal)
        assertEquals(108, initial.mala.beadsPerRound)

        repository.saveInstrumentSettings(initial.instrument.copy(instrument = "bell", goal = 500, isMuted = true))
        repository.saveStrikeCount(StrikeCount(date = LocalDate(2026, 12, 2), today = 12, allTime = 1200))
        repository.saveMalaSettings(initial.mala.copy(beadsPerRound = 54, phraseId = "custom", customPhrase = "Câu riêng"))
        repository.saveMalaProgress(MalaProgress(bead = 20, round = 2, isInProgress = true))

        val saved = repository.observePracticeSettings().first()
        assertEquals("bell", saved.instrument.instrument)
        assertEquals(500, saved.instrument.goal)
        assertEquals(true, saved.instrument.isMuted)
        assertEquals(StrikeCount(LocalDate(2026, 12, 2), 12, 1200), saved.strikes)
        assertEquals(54, saved.mala.beadsPerRound)
        assertEquals("Câu riêng", saved.mala.customPhrase)
        assertEquals(MalaProgress(20, 2, true), saved.malaProgress)
    }

    @Test
    fun `reader settings read the defaults then store each value and fall back on unknown ids`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = ReaderSettingsRepositoryImpl(manager)

        assertEquals(ReaderSettings(), repository.observeReaderSettings().first())

        val changed = ReaderSettings(
            fontStep = 4,
            background = ReaderBackground.IVORY,
            lineSpacing = ReaderLineSpacing.EXTRA_WIDE,
            isKeepScreenOn = false,
        )
        repository.saveReaderSettings(changed)

        assertEquals(changed, repository.observeReaderSettings().first())

        val unknown = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("display") to
                        """{"readerBackground":"sepia","readerFontStep":9,"readerLineSpacing":"huge"}""",
                ),
            ),
            backgroundScope,
        )
        assertEquals(
            ReaderSettings(fontStep = 4),
            ReaderSettingsRepositoryImpl(unknown).observeReaderSettings().first(),
        )
    }

    @Test
    fun `devotee info is empty by default and trims the stored name and address`() = runTest {
        val empty = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        assertEquals(DevoteeInfo("", ""), DevoteeSettingsRepositoryImpl(empty).observeDevoteeInfo().first())

        val stored = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("devotee") to """{"fullName":" Nguyễn Văn An ","address":"Hà Nội "}""",
                ),
            ),
            backgroundScope,
        )
        assertEquals(
            DevoteeInfo("Nguyễn Văn An", "Hà Nội"),
            DevoteeSettingsRepositoryImpl(stored).observeDevoteeInfo().first(),
        )
    }

    @Test
    fun `display settings reads two values from two prefs and saves correctly`() = runTest {
        val manager = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("display") to """{"fontLevel":"normal","themeMode":"system"}""",
                    stringPreferencesKey("app_shell") to """{"interest":"both","isAnalyticsEnabled":true}""",
                ),
            ),
            backgroundScope,
        )
        val repository = DisplaySettingsRepositoryImpl(manager)

        assertEquals(
            DisplaySettings(fontLevel = "normal", interest = "both"),
            repository.observeDisplaySettings().first(),
        )

        repository.saveDisplaySettings(DisplaySettings(fontLevel = "large", interest = "practice", isHapticEnabled = false))

        val updated = repository.observeDisplaySettings().first()
        assertEquals("large", updated.fontLevel)
        assertEquals("practice", updated.interest)
        assertFalse(updated.isHapticEnabled)
        assertEquals(false, manager.display.value?.isHapticEnabled)
    }

    @Test
    fun `display settings save keeps other fields unchanged`() = runTest {
        val manager = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("display") to
                        """{"fontLevel":"normal","themeMode":"system","readerFontStep":3,"readerBackground":"light"}""",
                    stringPreferencesKey("app_shell") to
                        """{"interest":"both","isAnalyticsEnabled":true,"reminderCardHiddenUntil":"2026-12-01"}""",
                ),
            ),
            backgroundScope,
        )
        val repository = DisplaySettingsRepositoryImpl(manager)

        repository.saveDisplaySettings(DisplaySettings(fontLevel = "xlarge", interest = "calendar"))

        val appShell = AppShellSettingsRepositoryImpl(manager).observeAppShellSettings().first()
        assertTrue(appShell.isAnalyticsEnabled)
        assertEquals(LocalDate(2026, 12, 1), appShell.reminderCardHiddenUntil)

        val readerSettings = ReaderSettingsRepositoryImpl(manager).observeReaderSettings().first()
        assertEquals(3, readerSettings.fontStep)
        assertEquals(ReaderBackground.LIGHT, readerSettings.background)

        val displayPrefs = manager.display.first()
        assertEquals("system", displayPrefs?.themeMode)
    }

    @Test
    fun `changeAnalyticsEnabled writes the flag and mapper includes new fields`() = runTest {
        val manager = DataStoreManager(
            FakePreferencesDataStore(
                mutablePreferencesOf(
                    stringPreferencesKey("app_shell") to
                        """{"isAnalyticsEnabled":true,"lastExportedAt":"2026-12-05"}""",
                ),
            ),
            backgroundScope,
        )
        val repository = AppShellSettingsRepositoryImpl(manager)

        val initial = repository.observeAppShellSettings().first()
        assertTrue(initial.isAnalyticsEnabled)
        assertEquals(LocalDate(2026, 12, 5), initial.lastExportedAt)

        repository.changeAnalyticsEnabled(false)

        val updated = repository.observeAppShellSettings().first()
        assertFalse(updated.isAnalyticsEnabled)
        assertEquals(LocalDate(2026, 12, 5), updated.lastExportedAt)
    }

    @Test
    fun `saveReminderSettings writes all eight fields and reads them back correctly`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = ReminderSettingsRepositoryImpl(manager)

        val newSettings = ReminderSettings(
            isMoonDaysEnabled = false,
            moonDayTime = LocalTime(20, 30),
            isMoonDayMorningEnabled = true,
            isOccasionsEnabled = false,
            occasionEnabled = mapOf("tet" to true, "vu_lan" to false),
            occasionDaysBefore = listOf(3, 1),
            occasionTime = LocalTime(8, 0),
            isAnniversariesEnabled = false,
        )

        repository.saveReminderSettings(newSettings)

        val readBack = repository.reminderSettings()
        assertEquals(false, readBack.isMoonDaysEnabled)
        assertEquals(LocalTime(20, 30), readBack.moonDayTime)
        assertEquals(true, readBack.isMoonDayMorningEnabled)
        assertEquals(false, readBack.isOccasionsEnabled)
        assertEquals(mapOf("tet" to true, "vu_lan" to false), readBack.occasionEnabled)
        assertEquals(listOf(3, 1), readBack.occasionDaysBefore)
        assertEquals(LocalTime(8, 0), readBack.occasionTime)
        assertEquals(false, readBack.isAnniversariesEnabled)
    }

    @Test
    fun `saveDevoteeInfo reads back correctly through observeDevoteeInfo`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = DevoteeSettingsRepositoryImpl(manager)

        repository.saveDevoteeInfo(DevoteeInfo(fullName = "Nguyễn Văn An", address = "Hà Nội"))

        assertEquals(
            DevoteeInfo(fullName = "Nguyễn Văn An", address = "Hà Nội"),
            repository.observeDevoteeInfo().first(),
        )
    }

    @Test
    fun `recordBackupExport reads back correctly through observeAppShellSettings`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = AppShellSettingsRepositoryImpl(manager)

        repository.recordBackupExport(LocalDate(2026, 12, 15))

        assertEquals(
            LocalDate(2026, 12, 15),
            repository.observeAppShellSettings().first().lastExportedAt,
        )
    }

    @Test
    fun `saveWidgetSettings then observeWidgetSettings reads back correctly`() = runTest {
        val manager = DataStoreManager(FakePreferencesDataStore(mutablePreferencesOf()), backgroundScope)
        val repository = WidgetSettingsRepositoryImpl(manager)
        val settings = WidgetSettings(
            styles = mapOf("small" to WidgetStyle("glass", 0.6f, "system", "large", true)),
            wideMode = "hours",
            countdownTarget = "deceased:1",
        )

        repository.saveWidgetSettings(settings)

        val readBack = repository.observeWidgetSettings().first()
        assertEquals(settings, readBack)
    }
}
