package com.decoutkhanqindev.hoadang.feature.today

import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.DayDeity
import com.decoutkhanqindev.hoadang.core.domain.calendar.DayOfficer
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMansion
import com.decoutkhanqindev.hoadang.core.common.Analytics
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
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class FakeCalendarRepository : CalendarRepository {
    var isFailing = false
    var lunarMonthGridDelay: Long = 0
    var almanacRules = ALMANAC_RULES
    private var lunarMonthGridDeferred: kotlinx.coroutines.CompletableDeferred<LunarMonthGrid>? = null

    override suspend fun day(date: LocalDate): CalendarDay {
        check(!isFailing) { "Calendar is failing" }
        return LunarCalendar.dayOf(date)
    }

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), almanacRules)

    override suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid {
        if (lunarMonthGridDelay > 0) {
            delay(lunarMonthGridDelay)
        }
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
            version = 2,
            goodHoursByDayChi = Chi.entries.associateWith { listOf(Chi.TIGER, Chi.DRAGON, Chi.SNAKE) },
            firstDeityDayChiByMonthChi = mapOf(
                Chi.TIGER to Chi.RAT, Chi.MONKEY to Chi.RAT,
                Chi.CAT to Chi.TIGER, Chi.ROOSTER to Chi.TIGER,
                Chi.DRAGON to Chi.DRAGON, Chi.DOG to Chi.DRAGON,
                Chi.SNAKE to Chi.HORSE, Chi.PIG to Chi.HORSE,
                Chi.HORSE to Chi.MONKEY, Chi.RAT to Chi.MONKEY,
                Chi.GOAT to Chi.DOG, Chi.OX to Chi.DOG,
            ),
            deities = listOf(
                DayDeity("Thanh Long", true),
                DayDeity("Minh Đường", true),
                DayDeity("Thiên Hình", false),
                DayDeity("Chu Tước", false),
                DayDeity("Kim Quỹ", true),
                DayDeity("Thiên Đức", true),
                DayDeity("Bạch Hổ", false),
                DayDeity("Ngọc Đường", true),
                DayDeity("Thiên Lao", false),
                DayDeity("Huyền Vũ", false),
                DayDeity("Tư Mệnh", true),
                DayDeity("Câu Trận", false),
            ),
            officers = listOf(
                DayOfficer("Kiến", listOf("Khai trương"), emptyList()),
                DayOfficer("Trừ", listOf("Cúng giải hạn"), emptyList()),
                DayOfficer("Mãn", listOf("Xuất hành"), emptyList()),
                DayOfficer("Bình", listOf("Sửa bếp"), emptyList()),
                DayOfficer("Định", listOf("Giao dịch", "Buôn bán"), listOf("Kiện tụng")),
                DayOfficer("Chấp", listOf("Xây đắp"), emptyList()),
                DayOfficer("Phá", listOf("Dỡ nhà cũ"), emptyList()),
                DayOfficer("Nguy", listOf("Cúng lễ"), emptyList()),
                DayOfficer("Thành", listOf("Khai trương"), emptyList()),
                DayOfficer("Thu", listOf("Thu hoạch"), emptyList()),
                DayOfficer("Khai", listOf("Động thổ"), emptyList()),
                DayOfficer("Bế", listOf("Đắp tường"), emptyList()),
            ),
            mansionStartDate = LocalDate(2026, 11, 12),
            mansions = listOf(
                LunarMansion("Giác Mộc Giao", true),
                LunarMansion("Cang Kim Long", false),
                LunarMansion("Đê Thổ Lạc", false),
                LunarMansion("Phòng Nhật Thố", true),
                LunarMansion("Tâm Nguyệt Hồ", false),
                LunarMansion("Vĩ Hỏa Hổ", true),
                LunarMansion("Cơ Thủy Báo", true),
                LunarMansion("Đẩu Mộc Giải", true),
                LunarMansion("Ngưu Kim Ngưu", false),
                LunarMansion("Nữ Thổ Bức", false),
                LunarMansion("Hư Nhật Thử", false),
                LunarMansion("Nguy Nguyệt Yến", false),
                LunarMansion("Thất Hỏa Trư", true),
                LunarMansion("Bích Thủy Du", true),
                LunarMansion("Khuê Mộc Lang", false),
                LunarMansion("Lâu Kim Cẩu", true),
                LunarMansion("Vị Thổ Trĩ", true),
                LunarMansion("Mão Nhật Kê", false),
                LunarMansion("Tất Nguyệt Ô", true),
                LunarMansion("Chủy Hỏa Hầu", false),
                LunarMansion("Sâm Thủy Viên", true),
                LunarMansion("Tỉnh Mộc Hãn", true),
                LunarMansion("Quỷ Kim Dương", false),
                LunarMansion("Liễu Thổ Chướng", false),
                LunarMansion("Tinh Nhật Mã", false),
                LunarMansion("Trương Nguyệt Lộc", true),
                LunarMansion("Dực Hỏa Xà", false),
                LunarMansion("Chẩn Thủy Dẫn", true),
            ),
            clashingCansByDayCan = mapOf(
                Can.GIAP to listOf(Can.MAU, Can.CANH),
                Can.AT to listOf(Can.KY, Can.TAN),
                Can.BINH to listOf(Can.CANH, Can.NHAM),
                Can.DINH to listOf(Can.TAN, Can.QUY),
                Can.MAU to listOf(Can.NHAM, Can.GIAP),
                Can.KY to listOf(Can.QUY, Can.AT),
                Can.CANH to listOf(Can.GIAP, Can.BINH),
                Can.TAN to listOf(Can.AT, Can.DINH),
                Can.NHAM to listOf(Can.BINH, Can.MAU),
                Can.QUY to listOf(Can.DINH, Can.KY),
            ),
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

class FakeOccasionRepository : OccasionRepository {
    override suspend fun occasions(): List<Occasion> = listOf(moonOccasion("mung1", 1, "p_mung1"), moonOccasion("ram", 15, "p_ram"))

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

    private fun moonOccasion(id: String, day: Int, prayerId: String) = Occasion(
        id = id,
        name = id,
        category = "moon",
        rule = OccasionDateRule.LunarMonthly(day),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = listOf(prayerId),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true,
    )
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
    isAnalyticsEnabled: Boolean = true,
    lastExportedAt: LocalDate? = null,
) : AppShellSettingsRepository {
    private val state = MutableStateFlow(
        AppShellSettings(
            isOnboardingDone = true,
            isPracticeFirst = isPracticeFirst,
            reminderCardHiddenUntil = reminderCardHiddenUntil,
            isAnalyticsEnabled = isAnalyticsEnabled,
            lastExportedAt = lastExportedAt,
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
