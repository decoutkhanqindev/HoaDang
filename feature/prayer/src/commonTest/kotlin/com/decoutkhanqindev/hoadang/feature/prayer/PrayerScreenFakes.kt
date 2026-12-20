package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReadingPositionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus

internal class FakeDevoteeSettingsRepository(info: DevoteeInfo = DevoteeInfo("", "")) : DevoteeSettingsRepository {
    val info = MutableStateFlow(info)

    override fun observeDevoteeInfo(): Flow<DevoteeInfo> = info

    override suspend fun saveDevoteeInfo(newInfo: DevoteeInfo) {
        info.value = newInfo
    }
}

internal class FakeCalendarRepository : CalendarRepository {
    var lunarMonthGridDelay: Long = 0

    override suspend fun day(date: LocalDate): CalendarDay = LunarCalendar.dayOf(date)

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay = error("Not used")

    override suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid {
        if (lunarMonthGridDelay > 0) {
            delay(lunarMonthGridDelay)
        }
        val month = LunarCalendar.lunarMonthContaining(date)
        val days = (0 until month.lengthDays).map { offset ->
            LunarCalendar.dayOf(month.firstDay.plus(offset, DateTimeUnit.DAY))
        }
        return LunarMonthGrid(month, days)
    }
}

internal class FakeDeceasedRepository : DeceasedRepository {
    override fun observeAll(): Flow<List<Deceased>> = flowOf(emptyList())

    override suspend fun get(id: Long): Deceased? = null

    override suspend fun save(deceased: Deceased): Long = deceased.id

    override suspend fun delete(id: Long) = Unit

    override suspend fun restore(deceased: Deceased) = Unit
}

internal class FakeOccasionRepository : OccasionRepository {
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

internal const val FILL_PRAYER_ID = "van_khan_mung1"

internal val fillPrayer = samplePrayer(FILL_PRAYER_ID, "Văn khấn mùng 1").copy(
    offerings = listOf(OfferingItem("Lễ vật mẫu", "Ghi chú mẫu")),
    body = listOf(
        PrayerBlock.Text("Mở đầu mẫu.\nNgày "),
        PrayerBlock.Field(PrayerField.LUNAR_DATE),
        PrayerBlock.Text(", người "),
        PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
        PrayerBlock.Text(" ở "),
        PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
        PrayerBlock.Text(".\n\nKết mẫu."),
    ),
)

internal val PRAYER_TIME_ZONE = TimeZone.of("Asia/Ho_Chi_Minh")

internal fun prayerViewModel(
    repository: FakePrayerRepository = prayerRepository(prayers = listOf(fillPrayer) + samplePrayers.drop(1)),
    readingStates: FakeReadingStateRepository = FakeReadingStateRepository(repository.favoriteIds),
    devotee: FakeDevoteeSettingsRepository = FakeDevoteeSettingsRepository(),
    analytics: FakeAnalytics = FakeAnalytics(),
    prayerId: String = FILL_PRAYER_ID,
    dateIso: String? = null,
    source: String = "category",
    settings: FakeReaderSettingsRepository = FakeReaderSettingsRepository(),
): PrayerViewModel = prayerViewModelWithCalendar(
    repository, readingStates, devotee, analytics, prayerId, dateIso, source, settings
).first

internal fun prayerViewModelWithCalendar(
    repository: FakePrayerRepository = prayerRepository(prayers = listOf(fillPrayer) + samplePrayers.drop(1)),
    readingStates: FakeReadingStateRepository = FakeReadingStateRepository(repository.favoriteIds),
    devotee: FakeDevoteeSettingsRepository = FakeDevoteeSettingsRepository(),
    analytics: FakeAnalytics = FakeAnalytics(),
    prayerId: String = FILL_PRAYER_ID,
    dateIso: String? = null,
    source: String = "category",
    settings: FakeReaderSettingsRepository = FakeReaderSettingsRepository(),
): Pair<PrayerViewModel, FakeCalendarRepository> {
    val calendar = FakeCalendarRepository()
    val deceased = FakeDeceasedRepository()
    return PrayerViewModel(
        args = PrayerArgs(prayerId = prayerId, dateIso = dateIso, deceasedId = null, source = source),
        getPrayersByIdsUseCase = GetPrayersByIdsUseCase(repository),
        getPrayerUseCase = GetPrayerUseCase(repository, deceased),
        getPrayerCategoriesUseCase = GetPrayerCategoriesUseCase(repository),
        getContentInfoUseCase = GetContentInfoUseCase(FixedContentRepository()),
        observeDevoteeInfoUseCase = ObserveDevoteeInfoUseCase(devotee),
        observeReadingStateUseCase = ObserveReadingStateUseCase(readingStates),
        saveReadingPositionUseCase = SaveReadingPositionUseCase(readingStates),
        toggleFavoriteUseCase = ToggleFavoriteUseCase(readingStates),
        observeReaderSettingsUseCase = ObserveReaderSettingsUseCase(settings),
        saveReaderSettingsUseCase = SaveReaderSettingsUseCase(settings),
        observeMonthGridUseCase = ObserveMonthGridUseCase(calendar, deceased, FakeOccasionRepository(), FixedContentRepository()),
        getLunarMonthGridUseCase = GetLunarMonthGridUseCase(calendar),
        analytics = analytics,
        clock = FixedClock(TEST_NOW),
        timeZone = { PRAYER_TIME_ZONE },
    ) to calendar
}
