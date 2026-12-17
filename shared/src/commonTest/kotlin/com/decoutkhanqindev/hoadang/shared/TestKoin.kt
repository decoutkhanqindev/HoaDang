package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.feature.practice.di.featurePracticeModule
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.feature.today.di.featureTodayModule
import com.decoutkhanqindev.hoadang.feature.calendar.di.featureCalendarModule
import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.shared.di.commonModule
import com.decoutkhanqindev.hoadang.shared.di.domainModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.binds
import org.koin.dsl.module

private class EmptyPreferencesDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
        transform(state.value).also { state.value = it }
}

private class SolarCalendarRepository : CalendarRepository {
    override suspend fun day(date: LocalDate): CalendarDay = LunarCalendar.dayOf(date)

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), AlmanacRules(0, emptyMap()))

    override suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid {
        val month = LunarCalendar.lunarMonthContaining(date)
        val lastDay = month.firstDay.plus(month.lengthDays - 1, DateTimeUnit.DAY)
        val gridStart = month.firstDay.minus(month.firstDay.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val gridEnd = lastDay.plus(7 - lastDay.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
        val days = (0..gridStart.daysUntil(gridEnd)).map { offset ->
            day(gridStart.plus(offset, DateTimeUnit.DAY))
        }
        return LunarMonthGrid(month, days)
    }
}

private class EmptyContentRepository : ContentRepository {
    override suspend fun phrases(): List<ChantPhrase> = emptyList()

    override suspend fun info(): ContentInfo = error("Not used")

    override fun observeInfo(): Flow<ContentInfo> = emptyFlow()

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules =
        AnniversaryRules(1, 2, LeapMonthRule.SAME_MONTH_REGULAR, MissingDay30Rule.USE_DAY_29, emptyMap())

    override suspend fun almanacRules(): AlmanacRules = AlmanacRules(0, emptyMap())
}

private class EmptyDeceasedRepository : DeceasedRepository {
    override fun observeAll(): Flow<List<Deceased>> = flowOf(emptyList())

    override suspend fun get(id: Long): Deceased? = null

    override suspend fun save(deceased: Deceased): Long = deceased.id

    override suspend fun delete(id: Long) = Unit

    override suspend fun restore(deceased: Deceased) = Unit
}

private class EmptyPersonalEventRepository : PersonalEventRepository {
    override fun observeAll(): Flow<List<PersonalEvent>> = flowOf(emptyList())

    override suspend fun get(id: Long): PersonalEvent? = null

    override suspend fun save(event: PersonalEvent): Long = event.id

    override suspend fun delete(id: Long) = Unit

    override suspend fun restore(event: PersonalEvent) = Unit
}

private class EmptyOccasionRepository : OccasionRepository {
    override suspend fun occasions(): List<Occasion> = emptyList()

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> = flowOf(emptySet())

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) = Unit

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> = emptyList()

    override suspend fun deleteOfferingChecks(key: String) = Unit

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) = Unit

    override fun customOfferings(key: String): kotlinx.coroutines.flow.Flow<List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>> =
        kotlinx.coroutines.flow.flowOf(emptyList())

    override suspend fun addCustomOffering(key: String, text: String) = Unit

    override suspend fun removeCustomOffering(key: String, id: Long) = Unit

    override suspend fun customOfferingsOf(key: String): List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering> = emptyList()

    override suspend fun deleteCustomOfferings(key: String) = Unit

    override suspend fun restoreCustomOfferings(offerings: List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>) = Unit

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) = Unit
}

private class FixedAppShellSettingsRepository : AppShellSettingsRepository {
    private val state = MutableStateFlow(
        AppShellSettings(
            isOnboardingDone = false,
            isPracticeFirst = false,
            reminderCardHiddenUntil = null,
            isAnalyticsEnabled = true,
            lastExportedAt = null,
        ),
    )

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

private class FixedReminderSettingsRepository : ReminderSettingsRepository {
    private val settings = ReminderSettings(
        isMoonDaysEnabled = true,
        moonDayTime = LocalTime(18, 0),
        isMoonDayMorningEnabled = false,
        isOccasionsEnabled = true,
        occasionEnabled = emptyMap(),
        occasionDaysBefore = listOf(7, 1),
        occasionTime = LocalTime(9, 0),
        isAnniversariesEnabled = true,
    )

    override suspend fun reminderSettings(): ReminderSettings = settings

    override fun observeReminderSettings(): Flow<ReminderSettings> = MutableStateFlow(settings)

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) = Unit

    override suspend fun saveReminderSettings(settings: ReminderSettings) = Unit
}

private class GrantedPermissionManager : PermissionManager {
    override val notification: StateFlow<PermissionStatus> = MutableStateFlow(PermissionStatus.GRANTED)
    override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

    override suspend fun requestNotification(): PermissionStatus = PermissionStatus.GRANTED
}

private class SilentSystemSettingsManager : SystemSettingsManager {
    override fun openNotificationSettings() = Unit

    override fun openExactAlarmSettings() = Unit

    override fun openAppSettings() = Unit

    override fun openEmail(to: String, subject: String, body: String): Boolean = false

    override fun openUrl(url: String): Boolean = false
}

private class SilentShareManager : ShareManager {
    override fun shareText(text: String) = Unit

    override suspend fun shareImage(png: ByteArray, text: String) = Unit

    override suspend fun saveImage(png: ByteArray): Boolean = true
}

private class SilentWidgetUpdater : WidgetUpdater {
    override suspend fun refresh() = Unit
}

private class SilentReminderScheduler : ReminderScheduler {
    override suspend fun reschedule() = Unit
}

private class EmptyPortraitManager : PortraitManager {
    override suspend fun pickImage(): String? = null

    override suspend fun loadForCrop(path: String, maxEdgePx: Int): ImageBitmap? = null

    override suspend fun saveCropped(sourcePath: String, crop: CropSpec): String? = null

    override suspend fun commit(tmpPath: String, deceasedId: Long): String? = null

    override suspend fun delete(relativePath: String) = Unit

    override suspend fun load(relativePath: String, maxEdgePx: Int): ImageBitmap? = null

    override suspend fun cleanTemp() = Unit

    override suspend fun moveToTrash(path: String): String? = null

    override suspend fun restoreFromTrash(trashPath: String): String? = null
}

private class EmptyPracticeSettingsRepository : PracticeSettingsRepository {
    private val state = MutableStateFlow(
        PracticeSettings(
            instrument = InstrumentSettings("mo", emptyMap(), 0.7f, false, true, 108, 60),
            strikes = StrikeCount(null, 0, 0),
            mala = MalaSettings(108, true, false, true, 0.6f, true, true, "a_di_da", ""),
            malaProgress = MalaProgress(0, 1, false),
        ),
    )

    override fun observePracticeSettings(): Flow<PracticeSettings> = state

    override suspend fun saveInstrumentSettings(settings: InstrumentSettings) = Unit

    override suspend fun saveStrikeCount(count: StrikeCount) = Unit

    override suspend fun saveMalaSettings(settings: MalaSettings) = Unit

    override suspend fun saveMalaProgress(progress: MalaProgress) = Unit
}

private class EmptyPracticeRepository : PracticeRepository {
    override suspend fun record(session: PracticeSession) = Unit

    override fun observeToday(today: LocalDate): Flow<PracticeStats> = flowOf(PracticeStats(0, 0, 0, 0, 0))
}

private class EmptyReadingStateRepository : ReadingStateRepository {
    override fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?> = flowOf(null)

    override suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int) = Unit

    override suspend fun toggleFavorite(contentType: ContentType, contentId: String) = Unit

    override fun observeInProgress(): Flow<ReadingState?> = flowOf(null)
}

private class EmptySutraRepository : SutraRepository {
    override suspend fun categories(): List<ContentCategory> = emptyList()

    override suspend fun byCategory(categoryId: String): List<Sutra> = emptyList()

    override suspend fun search(foldedQuery: String): List<Sutra> = emptyList()

    override suspend fun get(id: String): Sutra? = null

    override fun observeFavorites(): Flow<List<Sutra>> = flowOf(emptyList())
}

private class OffMindfulnessSettingsRepository : MindfulnessSettingsRepository {
    private val settings = MindfulnessSettings(false, 30, LocalTime(7, 0), LocalTime(21, 0), emptySet(), "bell_small", null)

    override suspend fun mindfulnessSettings(): MindfulnessSettings = settings

    override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = flowOf(settings)

    override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) = Unit

    override suspend fun skipMindfulnessUntil(date: LocalDate) = Unit
}

private class FixedWidgetSettingsRepository : WidgetSettingsRepository {
    private val settings = WidgetSettings(emptyMap(), "hours", "auto")

    override suspend fun widgetSettings(): WidgetSettings = settings

    override fun observeWidgetSettings(): Flow<WidgetSettings> = flowOf(settings)

    override suspend fun saveWidgetSettings(settings: WidgetSettings) = Unit
}

fun <T> withTestKoin(block: () -> T): T {
    startKoin {
        modules(
            commonModule,
            domainModule,
            featureTodayModule,
            featureCalendarModule,
            featurePracticeModule,
            module {
                single<CalendarRepository> { SolarCalendarRepository() }
                single<ContentRepository> { EmptyContentRepository() }
                single<DeceasedRepository> { EmptyDeceasedRepository() }
                single<PersonalEventRepository> { EmptyPersonalEventRepository() }
                single<OccasionRepository> { EmptyOccasionRepository() }
                single<AppShellSettingsRepository> { FixedAppShellSettingsRepository() }
                single<ReminderSettingsRepository> { FixedReminderSettingsRepository() }
                single<PermissionManager> { GrantedPermissionManager() }
                single<ShareManager> { SilentShareManager() }
                single<SystemSettingsManager> { SilentSystemSettingsManager() }
                single { EmptyPortraitManager() } binds arrayOf(PortraitManager::class, PortraitStorage::class)
                single<ReminderScheduler> { SilentReminderScheduler() }
                single<WidgetUpdater> { SilentWidgetUpdater() }
                single<PracticeSettingsRepository> { EmptyPracticeSettingsRepository() }
                single<PracticeRepository> { EmptyPracticeRepository() }
                single<ReadingStateRepository> { EmptyReadingStateRepository() }
                single<SutraRepository> { EmptySutraRepository() }
                single<MindfulnessSettingsRepository> { OffMindfulnessSettingsRepository() }
                single<WidgetSettingsRepository> { FixedWidgetSettingsRepository() }
                single { DataStoreManager(EmptyPreferencesDataStore(), CoroutineScope(SupervisorJob())) }
            },
        )
    }
    return try {
        block()
    } finally {
        stopKoin()
    }
}
