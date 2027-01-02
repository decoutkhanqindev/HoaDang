package com.decoutkhanqindev.hoadang.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileSaveResult
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class FakeDisplaySettingsRepository(settings: DisplaySettings) : DisplaySettingsRepository {
    val state = MutableStateFlow(settings)
    var saveShouldFail = false
    var flowNeverEmits = false
    private val neverFlow = MutableSharedFlow<DisplaySettings>(replay = 1)

    override fun observeDisplaySettings(): Flow<DisplaySettings> =
        if (flowNeverEmits) neverFlow
        else state

    override suspend fun saveDisplaySettings(settings: DisplaySettings) {
        if (saveShouldFail) error("Save display settings failed")
        state.value = settings
    }
}

class FakeReaderSettingsRepository(settings: ReaderSettings = ReaderSettings()) : ReaderSettingsRepository {
    val state = MutableStateFlow(settings)
    var saveShouldFail = false
    var flowNeverEmits = false
    private val neverFlow = MutableSharedFlow<ReaderSettings>(replay = 1)

    override fun observeReaderSettings(): Flow<ReaderSettings> =
        if (flowNeverEmits) neverFlow
        else state

    override suspend fun saveReaderSettings(settings: ReaderSettings) {
        if (saveShouldFail) error("Save reader settings failed")
        state.value = settings
    }
}

class FakeAppShellSettingsRepository(settings: AppShellSettings = defaultAppShellSettings()) : AppShellSettingsRepository {
    val state = MutableStateFlow(settings)
    var changeAnalyticsShouldFail = false

    override fun observeAppShellSettings(): Flow<AppShellSettings> = state

    override suspend fun hideReminderCardUntil(date: LocalDate) {
        state.value = state.value.copy(reminderCardHiddenUntil = date)
    }

    override suspend fun completeOnboarding() {
        state.value = state.value.copy(isOnboardingDone = true)
    }

    override suspend fun changeAnalyticsEnabled(isEnabled: Boolean) {
        if (changeAnalyticsShouldFail) error("Change analytics failed")
        state.value = state.value.copy(isAnalyticsEnabled = isEnabled)
    }

    override suspend fun recordBackupExport(date: LocalDate) {
        state.value = state.value.copy(lastExportedAt = date)
    }
}

class FakeReminderSettingsRepository(settings: ReminderSettings = defaultReminderSettings()) : ReminderSettingsRepository {
    val state = MutableStateFlow(settings)
    var saveShouldFail = false

    override suspend fun reminderSettings(): ReminderSettings = state.value

    override fun observeReminderSettings(): Flow<ReminderSettings> = state

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) = error("unused")

    override suspend fun saveReminderSettings(settings: ReminderSettings) {
        if (saveShouldFail) error("Save reminder settings failed")
        state.value = settings
    }
}

class FakeMindfulnessSettingsRepository(isEnabled: Boolean = false) : MindfulnessSettingsRepository {
    val state = MutableStateFlow(
        MindfulnessSettings(
            isEnabled = isEnabled,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = emptySet(),
            bellId = "bell_small",
            skipUntil = null,
        ),
    )
    var saveShouldFail = false

    override suspend fun mindfulnessSettings(): MindfulnessSettings = state.value

    override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = state

    override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) {
        if (saveShouldFail) error("Save mindfulness settings failed")
        state.value = settings
    }

    override suspend fun skipMindfulnessUntil(date: LocalDate) = error("unused")
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    override suspend fun reschedule() {
        rescheduleCount++
    }
}

class FakeBellScheduler : BellScheduler {
    var rescheduleCount = 0

    override suspend fun reschedule() {
        rescheduleCount++
    }
}

class FakeOccasionRepository(private val occasions: List<Occasion> = emptyList()) : OccasionRepository {
    override suspend fun occasions(): List<Occasion> = occasions

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> = error("unused")

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) = error("unused")

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> = error("unused")

    override suspend fun deleteOfferingChecks(key: String) = error("unused")

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) = error("unused")

    override fun customOfferings(key: String): kotlinx.coroutines.flow.Flow<List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>> =
        kotlinx.coroutines.flow.flowOf(emptyList())

    override suspend fun addCustomOffering(key: String, text: String) = Unit

    override suspend fun removeCustomOffering(key: String, id: Long) = Unit

    override suspend fun customOfferingsOf(key: String): List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering> = emptyList()

    override suspend fun deleteCustomOfferings(key: String) = Unit

    override suspend fun restoreCustomOfferings(offerings: List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>) = Unit

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) = Unit
}

class FakeDevoteeSettingsRepository(info: DevoteeInfo = DevoteeInfo(fullName = "", address = "")) : DevoteeSettingsRepository {
    val state = MutableStateFlow(info)

    override fun observeDevoteeInfo(): Flow<DevoteeInfo> = state

    override suspend fun saveDevoteeInfo(info: DevoteeInfo) {
        state.value = info
    }
}

class FakeCalendarRepository : CalendarRepository {
    override suspend fun day(date: LocalDate): CalendarDay = LunarCalendar.dayOf(date)

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = error("unused")

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), ALMANAC_RULES)

    override suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid = error("unused")

    private companion object {
        val ALMANAC_RULES = AlmanacRules(
            version = 1,
            goodHoursByDayChi = Chi.entries.associateWith { listOf(Chi.TIGER, Chi.DRAGON, Chi.SNAKE) },
        )
    }
}

class FakeContentRepository(
    private val info: ContentInfo? = null,
    private val updateAvailable: Boolean = false,
    private val isUpdateFailing: Boolean = false,
) : ContentRepository {
    override suspend fun info(): ContentInfo = info ?: error("Content info is missing")

    override fun observeInfo(): Flow<ContentInfo> = error("unused")

    override suspend fun checkForUpdate(): Boolean = if (isUpdateFailing) error("Update check failed") else updateAvailable

    override suspend fun holidays(year: Int): List<Holiday> = error("unused")

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules = AnniversaryRules(
        firstYear = 2020,
        finalYear = 2100,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap(),
    )

    override suspend fun almanacRules(): AlmanacRules = error("unused")

    override suspend fun phrases(): List<ChantPhrase> = error("unused")
}

class FakePermissionManager(status: PermissionStatus = PermissionStatus.GRANTED) : PermissionManager {
    override val notification = MutableStateFlow(status)
    override val exactAlarm = MutableStateFlow(true)

    override suspend fun requestNotification(): PermissionStatus = notification.value
}

class FakeWidgetManager(var types: Set<String> = emptySet()) : WidgetManager {
    override suspend fun writeSnapshot(snapshot: WidgetSnapshot) = error("unused")

    override suspend fun installedTypes(): Set<String> = types

    override suspend fun refresh() = error("unused")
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

fun defaultAppShellSettings() = AppShellSettings(
    isOnboardingDone = true,
    isPracticeFirst = false,
    reminderCardHiddenUntil = null,
    isAnalyticsEnabled = true,
    lastExportedAt = null,
)

fun defaultReminderSettings(
    isMoonDaysEnabled: Boolean = false,
    isOccasionsEnabled: Boolean = false,
    isAnniversariesEnabled: Boolean = false,
) = ReminderSettings(
    isMoonDaysEnabled = isMoonDaysEnabled,
    moonDayTime = LocalTime(18, 0),
    isMoonDayMorningEnabled = false,
    isOccasionsEnabled = isOccasionsEnabled,
    occasionEnabled = emptyMap(),
    occasionDaysBefore = listOf(7, 1),
    occasionTime = LocalTime(9, 0),
    isAnniversariesEnabled = isAnniversariesEnabled,
)

@OptIn(ExperimentalCoroutinesApi::class)
fun <V : ViewModel, E> viewModelTest(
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

class FakePrayerRepository(private val prayer: Prayer? = null) : PrayerRepository {
    override suspend fun categories(): List<ContentCategory> = error("unused")

    override suspend fun byCategory(categoryId: String): List<Prayer> = error("unused")

    override suspend fun search(foldedQuery: String): List<Prayer> = error("unused")

    override suspend fun get(id: String): Prayer? = prayer

    override fun observeFavorites(): Flow<List<Prayer>> = error("unused")

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> = error("unused")
}

class FakeBackupRepository(
    private val exportResult: Result<BackupFile> = Result.failure(Exception("unused")),
    private val readResult: BackupReadResult = BackupReadResult.NotBackup,
    private val importResult: Result<BackupSummary> = Result.failure(Exception("unused")),
) : BackupRepository {
    override suspend fun export(includePhotos: Boolean): Result<BackupFile> = exportResult

    override suspend fun readSummary(bytes: ByteArray): BackupReadResult = readResult

    override suspend fun import(bytes: ByteArray): Result<BackupSummary> = importResult
}

class FakeDeceasedRepository(private val deceased: List<Deceased> = emptyList()) : DeceasedRepository {
    private val state = MutableStateFlow(deceased)

    override fun observeAll(): Flow<List<Deceased>> = state

    override suspend fun get(id: Long): Deceased? = error("unused")

    override suspend fun save(deceased: Deceased): Long = error("unused")

    override suspend fun delete(id: Long) = error("unused")

    override suspend fun restore(deceased: Deceased) = error("unused")
}

class FakePersonalEventRepository(private val events: List<PersonalEvent> = emptyList()) : PersonalEventRepository {
    private val state = MutableStateFlow(events)

    override fun observeAll(): Flow<List<PersonalEvent>> = state

    override suspend fun get(id: Long): PersonalEvent? = error("unused")

    override suspend fun save(event: PersonalEvent): Long = error("unused")

    override suspend fun delete(id: Long) = error("unused")

    override suspend fun restore(event: PersonalEvent) = error("unused")
}

class FakeWidgetUpdater : WidgetUpdater {
    var refreshCount = 0

    override suspend fun refresh() {
        refreshCount++
    }
}

class FakeFileTransferManager(
    private val saveResult: FileSaveResult = FileSaveResult.SAVED,
    private val pickedBytes: ByteArray? = null,
) : FileTransferManager {
    var lastSavedFileName: String? = null
        private set
    var pickBackupCalls = 0
        private set
    var pickBackupDelay: Long = 0

    override suspend fun saveBackup(bytes: ByteArray, suggestedName: String): FileSaveResult {
        lastSavedFileName = suggestedName
        return saveResult
    }

    override suspend fun pickBackup(): ByteArray? {
        pickBackupCalls++
        if (pickBackupDelay > 0) delay(pickBackupDelay)
        return pickedBytes
    }
}

class FakeWidgetSettingsRepository(settings: WidgetSettings = WidgetSettings(emptyMap(), "hours", "auto")) : WidgetSettingsRepository {
    val state = MutableStateFlow(settings)
    var saveShouldFail = false

    override suspend fun widgetSettings(): WidgetSettings = state.value

    override fun observeWidgetSettings(): Flow<WidgetSettings> = state

    override suspend fun saveWidgetSettings(settings: WidgetSettings) {
        if (saveShouldFail) error("Save widget settings failed")
        state.value = settings
    }
}

class FakeAnalytics(override val isRemote: Boolean = false) : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}
