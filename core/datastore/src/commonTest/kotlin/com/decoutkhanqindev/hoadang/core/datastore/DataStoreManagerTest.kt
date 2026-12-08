package com.decoutkhanqindev.hoadang.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.datastore.model.ActiveMeditation
import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DevoteePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DisplayPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.PracticePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetStylePrefs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreManagerTest {
    @Test
    fun `every prefs starts at DEFAULT when nothing is stored`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)
    
        assertEquals(AppShellPrefs.DEFAULT, manager.appShell.filterNotNull().first())
        assertEquals(DisplayPrefs.DEFAULT, manager.display.filterNotNull().first())
        assertEquals(NotificationPrefs.DEFAULT, manager.notification.filterNotNull().first())
        assertEquals(DevoteePrefs.DEFAULT, manager.devotee.filterNotNull().first())
        assertEquals(PracticePrefs.DEFAULT, manager.practice.filterNotNull().first())
        assertEquals(MeditationPrefs.DEFAULT, manager.meditation.filterNotNull().first())
        assertEquals(WidgetPrefs.DEFAULT, manager.widget.filterNotNull().first())
    }

    @Test
    fun `update writes one JSON key and reads back the same prefs`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        manager.updateAppShell { it.copy(isOnboardingDone = true, interest = "calendar") }.join()
        val appShellValue = manager.appShell.filterNotNull().first()
        assertTrue(appShellValue.isOnboardingDone)
        assertEquals("calendar", appShellValue.interest)

        manager.updateDisplay { it.copy(fontLevel = "large", themeMode = "dark") }.join()
        val displayValue = manager.display.filterNotNull().first()
        assertEquals("large", displayValue.fontLevel)
        assertEquals("dark", displayValue.themeMode)

        manager.updateNotification { it.copy(isMoonDaysEnabled = false, moonDayTime = LocalTime(8, 30)) }.join()
        val notificationValue = manager.notification.filterNotNull().first()
        assertFalse(notificationValue.isMoonDaysEnabled)
        assertEquals(LocalTime(8, 30), notificationValue.moonDayTime)

        manager.updateDevotee { it.copy(fullName = "John Doe", address = "123 Main St") }.join()
        val devoteeValue = manager.devotee.filterNotNull().first()
        assertEquals("John Doe", devoteeValue.fullName)
        assertEquals("123 Main St", devoteeValue.address)

        manager.updatePractice { it.copy(goal = 216, instrument = "bell") }.join()
        val practiceValue = manager.practice.filterNotNull().first()
        assertEquals(216, practiceValue.goal)
        assertEquals("bell", practiceValue.instrument)

        manager.updateMeditation { it.copy(durationMinutes = 30, startBellId = "bell_small") }.join()
        val meditationValue = manager.meditation.filterNotNull().first()
        assertEquals(30, meditationValue.durationMinutes)
        assertEquals("bell_small", meditationValue.startBellId)

        manager.updateWidget { it.copy(wideMode = "quote", countdownTarget = "moon_day") }.join()
        val widgetValue = manager.widget.filterNotNull().first()
        assertEquals("quote", widgetValue.wideMode)
        assertEquals("moon_day", widgetValue.countdownTarget)

        val rawAppShell = fake.raw("app_shell")
        assertTrue(rawAppShell!!.contains("\"isOnboardingDone\":true"))
        val decodedAppShell = prefsJson.decodeFromString<AppShellPrefs>(rawAppShell)
        assertEquals(appShellValue, decodedAppShell)

        val rawPractice = fake.raw("practice")
        assertTrue(rawPractice!!.contains("\"goal\":216"))
        val decodedPractice = prefsJson.decodeFromString<PracticePrefs>(rawPractice)
        assertEquals(practiceValue, decodedPractice)
    }

    @Test
    fun `current reads a write the shared flow has not caught up with yet`() = runTest {
        val fake = FakePreferencesDataStore()
        val lagging = object : DataStore<Preferences> by fake {
            override val data: Flow<Preferences> = fake.data.onEach { delay(1) }
        }
        val manager = DataStoreManager(lagging, backgroundScope)
        manager.notification.filterNotNull().first()

        manager.updateNotification { it.copy(isMoonDaysEnabled = false) }.join()

        assertTrue(manager.notification.value!!.isMoonDaysEnabled)
        assertFalse(manager.currentNotification().isMoonDaysEnabled)
    }

    @Test
    fun `broken JSON falls back to DEFAULT and the next update starts from DEFAULT`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        fake.updateData { prefs ->
            prefs.toMutablePreferences().apply {
                this[stringPreferencesKey("practice")] = "{not json"
            }
        }

        val practiceValue = manager.practice.filterNotNull().first()
        assertEquals(PracticePrefs.DEFAULT, practiceValue)

        manager.updatePractice { it.copy(goal = 500) }.join()
        val afterUpdate = manager.practice.filterNotNull().first()
        assertEquals(500, afterUpdate.goal)
        assertEquals(PracticePrefs.DEFAULT.instrument, afterUpdate.instrument)
        assertEquals(PracticePrefs.DEFAULT.volume, afterUpdate.volume)
    }

    @Test
    fun `missing fields from an older version take their defaults`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        val partialJson = """{"isOnboardingDone":true}"""
        fake.updateData { prefs ->
            prefs.toMutablePreferences().apply {
                this[stringPreferencesKey("app_shell")] = partialJson
            }
        }

        val appShellValue = manager.appShell.filterNotNull().first()
        assertTrue(appShellValue.isOnboardingDone)
        assertEquals(AppShellPrefs.DEFAULT.interest, appShellValue.interest)
        assertEquals(AppShellPrefs.DEFAULT.isAnalyticsEnabled, appShellValue.isAnalyticsEnabled)
        assertEquals(AppShellPrefs.DEFAULT.lastOpenedVersion, appShellValue.lastOpenedVersion)
    }

    @Test
    fun `unknown fields are ignored and null in a non null field becomes its default`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        val jsonWithUnknown = """{"goal":null,"newField":1}"""
        fake.updateData { prefs ->
            prefs.toMutablePreferences().apply {
                this[stringPreferencesKey("practice")] = jsonWithUnknown
            }
        }

        val practiceValue = manager.practice.filterNotNull().first()
        assertEquals(PracticePrefs.DEFAULT.goal, practiceValue.goal)
    }

    @Test
    fun `meditation and widget round trip nested values`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        val testInstant = Instant.fromEpochSeconds(1700000000)
        val activeSession = ActiveMeditation(
            startedAt = testInstant,
            plannedSeconds = 1200,
            pausedAt = null,
            pausedTotalSeconds = 0
        )

        manager.updateMeditation {
            it.copy(
                activeSession = activeSession,
                windowStart = LocalTime(6, 30),
                windowEnd = LocalTime(22, 0),
                days = setOf(1, 3, 5),
                skipUntil = LocalDate(2024, 6, 15)
            )
        }.join()

        val meditationValue = manager.meditation.filterNotNull().first()
        assertEquals(activeSession, meditationValue.activeSession)
        assertEquals(LocalTime(6, 30), meditationValue.windowStart)
        assertEquals(LocalTime(22, 0), meditationValue.windowEnd)
        assertEquals(setOf(1, 3, 5), meditationValue.days)
        assertEquals(LocalDate(2024, 6, 15), meditationValue.skipUntil)

        val rawMeditation = fake.raw("meditation")
        assertTrue(rawMeditation!!.contains("\"windowStart\":\"06:30\""))
        val decodedMeditation = prefsJson.decodeFromString<MeditationPrefs>(rawMeditation)
        assertEquals(meditationValue, decodedMeditation)

        val styles = mapOf(
            "day_small" to WidgetStylePrefs(background = "solid", opacity = 0.8f),
            "day_wide" to WidgetStylePrefs(textColor = "dark", textSize = "xlarge")
        )
        manager.updateWidget {
            it.copy(styles = styles)
        }.join()

        val widgetValue = manager.widget.filterNotNull().first()
        assertEquals(2, widgetValue.styles.size)
        assertEquals("solid", widgetValue.styles["day_small"]?.background)
        assertEquals(0.8f, widgetValue.styles["day_small"]?.opacity)
        assertEquals("dark", widgetValue.styles["day_wide"]?.textColor)
        assertEquals("xlarge", widgetValue.styles["day_wide"]?.textSize)

        val rawWidget = fake.raw("widget")
        val decodedWidget = prefsJson.decodeFromString<WidgetPrefs>(rawWidget!!)
        assertEquals(widgetValue, decodedWidget)
    }

    @Test
    fun `two updates in a row both apply`() = runTest {
        val fake = FakePreferencesDataStore()
        val manager = DataStoreManager(fake, backgroundScope)

        manager.updateDisplay { it.copy(fontLevel = "large") }.join()
        manager.updateDisplay { it.copy(themeMode = "dark") }.join()

        val displayValue = manager.display.filterNotNull().first()
        assertEquals("large", displayValue.fontLevel)
        assertEquals("dark", displayValue.themeMode)
    }
}
