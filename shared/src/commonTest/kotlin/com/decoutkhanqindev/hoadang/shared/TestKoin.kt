package com.decoutkhanqindev.hoadang.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.decoutkhanqindev.hoadang.core.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.feature.today.di.featureTodayModule
import com.decoutkhanqindev.hoadang.shared.di.commonModule
import com.decoutkhanqindev.hoadang.shared.di.domainModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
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
}

private class EmptyContentRepository : ContentRepository {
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

fun <T> withTestKoin(block: () -> T): T {
    startKoin {
        modules(
            commonModule,
            domainModule,
            featureTodayModule,
            module {
                single<CalendarRepository> { SolarCalendarRepository() }
                single<ContentRepository> { EmptyContentRepository() }
                single<DeceasedRepository> { EmptyDeceasedRepository() }
                single<PersonalEventRepository> { EmptyPersonalEventRepository() }
                single<OccasionRepository> { EmptyOccasionRepository() }
                single<PermissionManager> { GrantedPermissionManager() }
                single<ShareManager> { SilentShareManager() }
                single<SystemSettingsManager> { SilentSystemSettingsManager() }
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
