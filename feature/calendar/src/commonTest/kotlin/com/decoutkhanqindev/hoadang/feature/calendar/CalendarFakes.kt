package com.decoutkhanqindev.hoadang.feature.calendar

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

class FakeCalendarRepository : CalendarRepository {
    var isFailing = false

    override suspend fun day(date: LocalDate): CalendarDay {
        check(!isFailing) { "Calendar is failing" }
        return LunarCalendar.dayOf(date)
    }

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), ALMANAC_RULES)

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

    companion object {
        val ALMANAC_RULES = AlmanacRules(
            version = 1,
            goodHoursByDayChi = Chi.entries.associateWith { listOf(Chi.TIGER, Chi.DRAGON, Chi.SNAKE) },
        )
    }
}

class FakeContentRepository(
    private val holidayList: List<Holiday> = emptyList(),
    private val holidayYears: List<Int> = emptyList(),
    private val prayerIds: Map<AnniversaryKind, String> = emptyMap(),
) : ContentRepository {
    override suspend fun phrases(): List<ChantPhrase> = emptyList()

    override suspend fun info(): ContentInfo =
        ContentInfo(1, "1.0", LocalDate(2026, 1, 1), LocalDate(2026, 12, 1), holidayYears)

    override fun observeInfo(): Flow<ContentInfo> =
        flowOf(ContentInfo(1, "1.0", LocalDate(2026, 1, 1), LocalDate(2026, 1, 1), emptyList()))

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = holidayList.filter { it.from.year == year }

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules = AnniversaryRules(
        firstYear = 1,
        finalYear = 2,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = prayerIds,
    )

    override suspend fun almanacRules(): AlmanacRules = FakeCalendarRepository.ALMANAC_RULES
}

class FakeDeceasedRepository(deceasedList: List<Deceased> = emptyList()) : DeceasedRepository {
    val all = MutableStateFlow(deceasedList)

    override fun observeAll(): Flow<List<Deceased>> = all

    override suspend fun get(id: Long): Deceased? = all.value.find { it.id == id }

    override suspend fun save(deceased: Deceased): Long {
        val id = if (deceased.id == 0L) (all.value.maxOfOrNull { it.id } ?: 0L) + 1 else deceased.id
        all.value = all.value.filterNot { it.id == id } + deceased.copy(id = id)
        return id
    }

    override suspend fun delete(id: Long) {
        all.value = all.value.filterNot { it.id == id }
    }

    override suspend fun restore(deceased: Deceased) {
        all.value = (all.value + deceased).sortedBy { it.id }
    }
}

class FakePersonalEventRepository(events: List<PersonalEvent> = emptyList()) : PersonalEventRepository {
    val all = MutableStateFlow(events)

    override fun observeAll(): Flow<List<PersonalEvent>> = all

    override suspend fun get(id: Long): PersonalEvent? = all.value.find { it.id == id }

    override suspend fun save(event: PersonalEvent): Long {
        val id = if (event.id == 0L) (all.value.maxOfOrNull { it.id } ?: 0L) + 1 else event.id
        all.value = all.value.filterNot { it.id == id } + event.copy(id = id)
        return id
    }

    override suspend fun delete(id: Long) {
        all.value = all.value.filterNot { it.id == id }
    }

    override suspend fun restore(event: PersonalEvent) {
        all.value = (all.value + event).sortedBy { it.id }
    }
}

class FakePortraitManager : PortraitManager {
    val deleted = mutableListOf<String>()
    var cropImage: ImageBitmap? = null
    var croppedPath: String? = "portraits/tmp/cropped.jpg"

    override suspend fun pickImage(): String? = null

    override suspend fun loadForCrop(path: String, maxEdgePx: Int): ImageBitmap? = cropImage

    override suspend fun saveCropped(sourcePath: String, crop: CropSpec): String? = croppedPath

    override suspend fun commit(tmpPath: String, deceasedId: Long): String? = "portraits/$deceasedId.jpg"

    override suspend fun delete(relativePath: String) {
        deleted += relativePath
    }

    override suspend fun load(relativePath: String, maxEdgePx: Int): ImageBitmap? = null

    override suspend fun cleanTemp() = Unit

    override suspend fun moveToTrash(path: String): String? = "portraits/tmp/${path.substringAfterLast('/')}"

    override suspend fun restoreFromTrash(trashPath: String): String? = "portraits/${trashPath.substringAfterLast('/')}"
}

class FakeOccasionRepository(private val occasions: List<Occasion> = emptyList()) : OccasionRepository {
    val checks = MutableStateFlow<List<OfferingCheck>>(emptyList())
    val customOfferings = MutableStateFlow<List<CustomOffering>>(emptyList())

    override suspend fun occasions(): List<Occasion> = occasions

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> = checks.map { list ->
        list.filter { it.key == key && it.instanceDate == instanceDate }.map { it.itemIndex }.toSet()
    }

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) {
        val current = checks.value
        val existing = current.find { it.key == key && it.instanceDate == instanceDate && it.itemIndex == index }
        checks.value = if (existing != null) current - existing else current + OfferingCheck(key, instanceDate, index, Instant.fromEpochSeconds(0))
    }

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> = checks.value.filter { it.key == key }

    override suspend fun deleteOfferingChecks(key: String) {
        checks.value = checks.value.filterNot { it.key == key }
    }

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) {
        this.checks.value = this.checks.value + checks
    }

    override fun customOfferings(key: String): Flow<List<CustomOffering>> =
        customOfferings.map { list -> list.filter { it.key == key } }

    override suspend fun addCustomOffering(key: String, text: String) {
        val id = (customOfferings.value.maxOfOrNull { it.id } ?: 0L) + 1
        customOfferings.value = customOfferings.value + CustomOffering(id = id, key = key, text = text)
    }

    override suspend fun removeCustomOffering(key: String, id: Long) {
        customOfferings.value = customOfferings.value.filterNot { it.id == id }
        checks.value = checks.value.filterNot { it.key == key && it.itemIndex == -id.toInt() }
    }

    override suspend fun customOfferingsOf(key: String): List<CustomOffering> = customOfferings.value.filter { it.key == key }

    override suspend fun deleteCustomOfferings(key: String) {
        customOfferings.value = customOfferings.value.filterNot { it.key == key }
    }

    override suspend fun restoreCustomOfferings(offerings: List<CustomOffering>) {
        customOfferings.value = customOfferings.value + offerings
    }

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) = Unit
}

class FakePrayerRepository(private val prayers: List<Prayer> = emptyList()) : PrayerRepository {
    override suspend fun categories(): List<ContentCategory> = emptyList()

    override suspend fun byCategory(categoryId: String): List<Prayer> = prayers.filter { it.categoryId == categoryId }

    override suspend fun search(foldedQuery: String): List<Prayer> = emptyList()

    override suspend fun get(id: String): Prayer? = prayers.find { it.id == id }

    override fun observeFavorites(): Flow<List<Prayer>> = flowOf(emptyList())

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> = flowOf(emptyList())
}

class FakeReminderScheduler : ReminderScheduler {
    var count = 0
        private set

    override suspend fun reschedule() {
        count++
    }
}

class FakeWidgetUpdater : WidgetUpdater {
    var refreshCount = 0
        private set

    override suspend fun refresh() {
        refreshCount++
    }
}

class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}
