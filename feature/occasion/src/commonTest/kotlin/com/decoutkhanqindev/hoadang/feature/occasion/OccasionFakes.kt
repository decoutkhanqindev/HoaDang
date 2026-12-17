package com.decoutkhanqindev.hoadang.feature.occasion

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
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
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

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

class FakeContentRepository(private val quotes: Map<LocalDate, DailyQuote> = emptyMap()) : ContentRepository {
    override suspend fun phrases(): List<ChantPhrase> = emptyList()

    override suspend fun info(): ContentInfo = error("Not used")

    override fun observeInfo(): Flow<ContentInfo> =
        flowOf(ContentInfo(1, "1.0", LocalDate(2026, 1, 1), LocalDate(2026, 1, 1), emptyList()))

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = quotes[date]

    override suspend fun anniversaryRules(): AnniversaryRules = AnniversaryRules(
        firstYear = 1,
        finalYear = 2,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap(),
    )

    override suspend fun almanacRules(): AlmanacRules = FakeCalendarRepository.ALMANAC_RULES
}

class FakeDeceasedRepository : DeceasedRepository {
    override fun observeAll(): Flow<List<Deceased>> = flowOf(emptyList())

    override suspend fun get(id: Long): Deceased? = null

    override suspend fun save(deceased: Deceased): Long = deceased.id

    override suspend fun delete(id: Long) = Unit

    override suspend fun restore(deceased: Deceased) = Unit
}

class FakePersonalEventRepository : PersonalEventRepository {
    override fun observeAll(): Flow<List<PersonalEvent>> = flowOf(emptyList())

    override suspend fun get(id: Long): PersonalEvent? = null

    override suspend fun save(event: PersonalEvent): Long = event.id

    override suspend fun delete(id: Long) = Unit

    override suspend fun restore(event: PersonalEvent) = Unit
}

class FakeOccasionRepository(
    private val occasions: List<Occasion> = sampleOccasions(),
) : OccasionRepository {
    val checks = MutableStateFlow<Map<Pair<String, LocalDate>, Set<Int>>>(emptyMap())
    val customs = MutableStateFlow<List<CustomOffering>>(emptyList())

    override suspend fun occasions(): List<Occasion> = occasions

    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> =
        checks.map { it[key to instanceDate].orEmpty() }

    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) {
        val current = checks.value[key to instanceDate].orEmpty()
        checks.value = checks.value + ((key to instanceDate) to if (index in current) current - index else current + index)
    }

    override suspend fun offeringChecksOf(key: String): List<OfferingCheck> = emptyList()

    override suspend fun deleteOfferingChecks(key: String) = Unit

    override suspend fun restoreOfferingChecks(checks: List<OfferingCheck>) = Unit

    override fun customOfferings(key: String): Flow<List<CustomOffering>> =
        customs.map { list -> list.filter { it.key == key } }

    override suspend fun addCustomOffering(key: String, text: String) {
        val id = (customs.value.maxOfOrNull { it.id } ?: 0L) + 1
        customs.value = customs.value + CustomOffering(id = id, key = key, text = text)
    }

    override suspend fun removeCustomOffering(key: String, id: Long) {
        customs.value = customs.value.filterNot { it.id == id }
        checks.value = checks.value.mapValues { (entryKey, indices) -> if (entryKey.first == key) indices - (-id.toInt()) else indices }
    }

    override suspend fun customOfferingsOf(key: String): List<CustomOffering> = customs.value.filter { it.key == key }

    override suspend fun deleteCustomOfferings(key: String) {
        customs.value = customs.value.filterNot { it.key == key }
    }

    override suspend fun restoreCustomOfferings(offerings: List<CustomOffering>) {
        customs.value = customs.value + offerings
    }

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) = Unit
}

class FakePrayerRepository(
    private val prayers: Map<String, Prayer> = emptyMap(),
) : PrayerRepository {
    override suspend fun categories(): List<com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory> = emptyList()

    override suspend fun byCategory(categoryId: String): List<Prayer> = emptyList()

    override suspend fun get(id: String): Prayer? = prayers[id]

    override suspend fun search(foldedQuery: String): List<Prayer> = emptyList()

    override fun observeFavorites(): Flow<List<Prayer>> = flowOf(emptyList())

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> = flowOf(emptyList())
}

class FakePermissionManager(status: PermissionStatus = PermissionStatus.GRANTED) : PermissionManager {
    override val notification = MutableStateFlow(status)
    override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

    override suspend fun requestNotification(): PermissionStatus = notification.value
}

class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}

class FakeAppShellSettingsRepository(
    isPracticeFirst: Boolean = false,
    reminderCardHiddenUntil: LocalDate? = null,
) : AppShellSettingsRepository {
    private val state = MutableStateFlow(
        AppShellSettings(
            isOnboardingDone = true,
            isPracticeFirst = isPracticeFirst,
            reminderCardHiddenUntil = reminderCardHiddenUntil,
            isAnalyticsEnabled = true,
            lastExportedAt = null,
        ),
    )
    val settings: StateFlow<AppShellSettings> = state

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

class FakeReminderSettingsRepository(
    isMoonDaysEnabled: Boolean = true,
) : ReminderSettingsRepository {
    private val state = MutableStateFlow(
        ReminderSettings(
            isMoonDaysEnabled = isMoonDaysEnabled,
            moonDayTime = LocalTime(18, 0),
            isMoonDayMorningEnabled = false,
            isOccasionsEnabled = true,
            occasionEnabled = emptyMap(),
            occasionDaysBefore = listOf(7, 1),
            occasionTime = LocalTime(9, 0),
            isAnniversariesEnabled = true,
        ),
    )

    override suspend fun reminderSettings(): ReminderSettings = state.value

    override fun observeReminderSettings(): Flow<ReminderSettings> = state

    override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) {
        state.value = state.value.copy(occasionEnabled = state.value.occasionEnabled + (occasionId to isEnabled))
    }

    override suspend fun saveReminderSettings(settings: ReminderSettings) {
        state.value = settings
    }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    override suspend fun reschedule() {
        rescheduleCount++
    }
}

class FakeShareManager : ShareManager {
    var lastSharedText: String? = null

    override fun shareText(text: String) {
        lastSharedText = text
    }

    override suspend fun shareImage(png: ByteArray, text: String) = Unit

    override suspend fun saveImage(png: ByteArray): Boolean = true
}

fun sampleOccasions(): List<Occasion> = listOf(
    Occasion(
        id = "mung1",
        name = "Mùng 1",
        category = "moon",
        rule = OccasionDateRule.LunarMonthly(1),
        summary = "Văn khấn mùng 1, sắm lễ hương hoa, trầu cau",
        offerings = listOf(
            OfferingItem("Hương, hoa, trầu cau", null),
            OfferingItem("Nước sạch", null),
        ),
        vegetarianOfferings = null,
        prayerIds = listOf("p_mung1"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true,
    ),
    Occasion(
        id = "ram",
        name = "Rằm",
        category = "moon",
        rule = OccasionDateRule.LunarMonthly(15),
        summary = "Văn khấn rằm, sắm lễ hương hoa",
        offerings = listOf(
            OfferingItem("Hương, hoa, trầu cau", null),
            OfferingItem("Nước sạch", null),
        ),
        vegetarianOfferings = null,
        prayerIds = listOf("p_ram"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true,
    ),
    Occasion(
        id = "tet_ong_tao",
        name = "Tết ông Công ông Táo",
        category = "Tết",
        rule = OccasionDateRule.LunarYearly(12, 23),
        summary = "Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm cúng trước giờ Ngọ.",
        offerings = listOf(
            OfferingItem("Mũ ông Công, áo, hia (giấy)", "Một bộ cho mỗi vị"),
            OfferingItem("Cá chép", "Cá sống thả ở ao hồ sạch, hoặc cá giấy"),
            OfferingItem("Hương, hoa, nến, trầu cau", null),
            OfferingItem("Mâm cỗ mặn: gà luộc, xôi, canh", "Chuyển sang mâm chay nếu nhà ăn chay"),
            OfferingItem("Rượu, nước, hoa quả", null),
        ),
        vegetarianOfferings = listOf(
            OfferingItem("Mũ ông Công, áo, hia (giấy)", "Một bộ cho mỗi vị"),
            OfferingItem("Cá chép giấy", null),
            OfferingItem("Hương, hoa, nến, trầu cau", null),
            OfferingItem("Mâm cỗ chay", null),
            OfferingItem("Nước, hoa quả", null),
        ),
        prayerIds = listOf("p_ong_tao"),
        tips = listOf(
            "Cúng trước 12 giờ trưa ngày 23 tháng Chạp.",
            "Thả cá ở nơi nước sạch, không thả cả túi ni lông.",
        ),
        isDayOff = false,
        isReminderDefault = true,
    ),
    Occasion(
        id = "tet_nguyen_dan",
        name = "Tết Nguyên Đán",
        category = "Tết",
        rule = OccasionDateRule.LunarYearly(1, 1),
        summary = "Tết cổ truyền của dân tộc Việt Nam.",
        offerings = listOf(
            OfferingItem("Bánh chưng, bánh tét", null),
            OfferingItem("Mâm cỗ Tết", null),
        ),
        vegetarianOfferings = null,
        prayerIds = listOf("p_giao_thua"),
        tips = emptyList(),
        isDayOff = true,
        isReminderDefault = true,
    ),
)

fun samplePrayers(): Map<String, Prayer> = mapOf(
    "p_mung1" to Prayer(
        id = "p_mung1",
        code = "van_khan_mung1",
        title = "Văn khấn mùng 1",
        categoryId = "moon",
        minutes = 3,
        whenToUse = "Đọc vào sáng mùng 1 âm lịch",
        offerings = emptyList(),
        body = emptyList(),
        source = "Cổ truyền",
        reviewedBy = "Admin",
        reviewedAt = LocalDate(2026, 1, 1),
    ),
    "p_ram" to Prayer(
        id = "p_ram",
        code = "van_khan_ram",
        title = "Văn khấn rằm",
        categoryId = "moon",
        minutes = 3,
        whenToUse = "Đọc vào sáng rằm âm lịch",
        offerings = emptyList(),
        body = emptyList(),
        source = "Cổ truyền",
        reviewedBy = "Admin",
        reviewedAt = LocalDate(2026, 1, 1),
    ),
    "p_ong_tao" to Prayer(
        id = "p_ong_tao",
        code = "van_khan_ong_cong_ong_tao",
        title = "Văn khấn ông Công ông Táo",
        categoryId = "tet",
        minutes = 4,
        whenToUse = "Đọc trước mâm cúng",
        offerings = emptyList(),
        body = emptyList(),
        source = "Cổ truyền",
        reviewedBy = "Admin",
        reviewedAt = LocalDate(2026, 1, 1),
    ),
)
