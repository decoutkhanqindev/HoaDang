package com.decoutkhanqindev.hoadang.feature.today

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.calendar.Chi
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

class FakeCalendarRepository : CalendarRepository {
    var isFailing = false

    override suspend fun day(date: LocalDate): CalendarDay {
        check(!isFailing) { "Calendar is failing" }
        return LunarCalendar.dayOf(date)
    }

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay = Almanac.evaluate(day(date), ALMANAC_RULES)

    companion object {
        val ALMANAC_RULES = AlmanacRules(
            version = 1,
            goodHoursByDayChi = Chi.entries.associateWith { listOf(Chi.TIGER, Chi.DRAGON, Chi.SNAKE) },
        )
    }
}

class FakeContentRepository(private val quotes: Map<LocalDate, DailyQuote> = emptyMap()) : ContentRepository {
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

class FakePreferencesDataStore(initial: Preferences) : DataStore<Preferences> {
    private val state = MutableStateFlow(initial)

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
        transform(state.value).also { state.value = it }
}

fun todayPreferences(
    interest: String = "both",
    reminderCardHiddenUntil: String? = null,
    isMoonDaysEnabled: Boolean = true,
): Preferences = mutablePreferencesOf(
    stringPreferencesKey("app_shell") to buildString {
        append("""{"isOnboardingDone":true,"interest":"$interest"""")
        if (reminderCardHiddenUntil != null) append(""","reminderCardHiddenUntil":"$reminderCardHiddenUntil"""")
        append("}")
    },
    stringPreferencesKey("notification") to """{"isMoonDaysEnabled":$isMoonDaysEnabled}""",
)
