package com.decoutkhanqindev.hoadang.feature.onboarding

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlin.time.Clock

class FakeDisplaySettingsRepository(settings: DisplaySettings = defaultDisplaySettings()) : DisplaySettingsRepository {
    val state = MutableStateFlow(settings)

    override fun observeDisplaySettings(): Flow<DisplaySettings> = state

    override suspend fun saveDisplaySettings(settings: DisplaySettings) {
        state.value = settings
    }
}

class FakeAppShellSettingsRepository(settings: AppShellSettings = defaultAppShellSettings()) : AppShellSettingsRepository {
    val state = MutableStateFlow(settings)

    override fun observeAppShellSettings(): Flow<AppShellSettings> = state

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

class FakeReminderSettingsRepository(settings: ReminderSettings = defaultReminderSettings()) : ReminderSettingsRepository {
    val state = MutableStateFlow(settings)

    override suspend fun reminderSettings(): ReminderSettings = state.value

    override fun observeReminderSettings(): Flow<ReminderSettings> = state

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) = error("unused")

    override suspend fun saveReminderSettings(settings: ReminderSettings) {
        state.value = settings
    }
}

class FakeCalendarRepository : CalendarRepository {
    override suspend fun day(date: LocalDate): CalendarDay = LunarCalendar.dayOf(date)

    override suspend fun month(year: Int, month: Int): List<CalendarDay> =
        generateSequence(LocalDate(year, month, 1)) { it.plus(1, DateTimeUnit.DAY) }
            .takeWhile { it.month.number == month }
            .map { LunarCalendar.dayOf(it) }
            .toList()

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), ALMANAC_RULES)

    override suspend fun lunarMonthGrid(date: LocalDate) = error("unused")

    private companion object {
        val ALMANAC_RULES = AlmanacRules(
            version = 1,
            goodHoursByDayChi = Chi.entries.associateWith { listOf(Chi.TIGER, Chi.DRAGON, Chi.SNAKE) },
        )
    }
}

class FakeDeceasedRepository(deceased: List<Deceased> = emptyList()) : DeceasedRepository {
    private val state = MutableStateFlow(deceased)

    override fun observeAll(): Flow<List<Deceased>> = state

    override suspend fun get(id: Long): Deceased? = error("unused")

    override suspend fun save(deceased: Deceased): Long = error("unused")

    override suspend fun delete(id: Long) = error("unused")

    override suspend fun restore(deceased: Deceased) = error("unused")
}

class FakePersonalEventRepository(events: List<PersonalEvent> = emptyList()) : PersonalEventRepository {
    private val state = MutableStateFlow(events)

    override fun observeAll(): Flow<List<PersonalEvent>> = state

    override suspend fun get(id: Long): PersonalEvent? = error("unused")

    override suspend fun save(event: PersonalEvent): Long = error("unused")

    override suspend fun delete(id: Long) = error("unused")

    override suspend fun restore(event: PersonalEvent) = error("unused")
}

class FakeOccasionRepository : OccasionRepository {
    override suspend fun occasions() = emptyList<com.decoutkhanqindev.hoadang.core.domain.model.Occasion>()

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> = error("unused")

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) = error("unused")

    override suspend fun offeringChecksOf(key: String) = error("unused")

    override suspend fun deleteOfferingChecks(key: String) = error("unused")

    override suspend fun restoreOfferingChecks(checks: List<com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck>) = error("unused")

    override fun customOfferings(key: String): kotlinx.coroutines.flow.Flow<List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>> =
        kotlinx.coroutines.flow.flowOf(emptyList())

    override suspend fun addCustomOffering(key: String, text: String) = Unit

    override suspend fun removeCustomOffering(key: String, id: Long) = Unit

    override suspend fun customOfferingsOf(key: String): List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering> = emptyList()

    override suspend fun deleteCustomOfferings(key: String) = Unit

    override suspend fun restoreCustomOfferings(offerings: List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>) = Unit
}

class FakeContentRepository : ContentRepository {
    override suspend fun info(): ContentInfo = error("unused")

    override fun observeInfo(): Flow<ContentInfo> = flowOf(
        ContentInfo(
            packVersion = 1,
            contentVersion = "1",
            updatedAt = LocalDate(2026, 1, 1),
            holidaysUpdatedAt = LocalDate(2026, 1, 1),
            holidayYears = emptyList(),
        ),
    )

    override suspend fun checkForUpdate(): Boolean = error("unused")

    override suspend fun holidays(year: Int) = emptyList<Holiday>()

    override suspend fun quote(date: LocalDate) = null

    override suspend fun anniversaryRules(): AnniversaryRules = AnniversaryRules(
        firstYear = 1900,
        finalYear = 2100,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap(),
    )

    override suspend fun almanacRules() = error("unused")

    override suspend fun phrases() = error("unused")
}

class FakeWidgetSettingsRepository(private val isFailing: Boolean = false) : WidgetSettingsRepository {
    private val settings = MutableStateFlow(WidgetSettings(styles = emptyMap(), wideMode = "hours", countdownTarget = "auto"))

    override suspend fun widgetSettings(): WidgetSettings = if (isFailing) error("Widget settings failed") else settings.value

    override fun observeWidgetSettings(): Flow<WidgetSettings> = settings

    override suspend fun saveWidgetSettings(settings: WidgetSettings) {
        this.settings.value = settings
    }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    override suspend fun reschedule() {
        rescheduleCount++
    }
}

class FakePermissionManager(status: PermissionStatus = PermissionStatus.GRANTED) : PermissionManager {
    override val notification = MutableStateFlow(status)
    override val exactAlarm = MutableStateFlow(true)

    override suspend fun requestNotification(): PermissionStatus = notification.value
}

class FakeAppInfoManager(
    override val versionName: String = "1.0.0",
    override val versionCode: Long = 100,
    override val osVersion: String = "Android 16",
    override val isIos: Boolean = false,
    override val storeUrl: String? = null,
    override val privacyPolicyUrl: String? = null,
    override val feedbackEmail: String? = null,
) : AppInfoManager

class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events.add(event to params)
    }
}

fun defaultDisplaySettings() = DisplaySettings(
    fontLevel = "normal",
    themeMode = "system",
    interest = "both",
)

fun defaultReminderSettings() = ReminderSettings(
    isMoonDaysEnabled = false,
    moonDayTime = LocalTime(18, 0),
    isMoonDayMorningEnabled = false,
    isOccasionsEnabled = false,
    occasionEnabled = emptyMap(),
    occasionDaysBefore = listOf(7, 1),
    occasionTime = LocalTime(9, 0),
    isAnniversariesEnabled = false,
)

fun defaultAppShellSettings() = AppShellSettings(
    isOnboardingDone = false,
    isPracticeFirst = false,
    reminderCardHiddenUntil = null,
    isAnalyticsEnabled = true,
    lastExportedAt = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
fun <V : androidx.lifecycle.ViewModel, E> viewModelTest(
    create: TestScope.() -> V,
    effects: (V) -> Flow<E>,
    block: suspend TestScope.(V, List<E>) -> Unit,
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val viewModel = create()
        val collected = mutableListOf<E>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { effects(viewModel).toList(collected) }
        try {
            runCurrent()
            block(viewModel, collected)
        } finally {
            viewModel.viewModelScope.cancel()
            runCurrent()
        }
    } finally {
        Dispatchers.resetMain()
    }
}
