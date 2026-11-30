package com.decoutkhanqindev.hoadang.shared

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.SearchPrayersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.shared.di.appModules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class KoinGraphTest {
    @Test
    fun `the real graph resolves the data layer and its use cases run`() = runTest {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = koinApplication { modules(appModules(androidPlatformModule(context))) }
        val koin = app.koin
        val today = LocalDate(2026, 12, 16)

        try {
            koin.get<DataStoreManager>()
            koin.get<CalendarRepository>()
            koin.get<DeceasedRepository>()
            koin.get<PersonalEventRepository>()
            koin.get<OccasionRepository>()
            koin.get<PrayerRepository>()
            koin.get<SutraRepository>()
            koin.get<ReadingStateRepository>()
            koin.get<PracticeRepository>()
            koin.get<ContentRepository>()
            koin.get<BackupRepository>()
            koin.get<ReminderSettingsRepository>()
            koin.get<MindfulnessSettingsRepository>()
            koin.get<WidgetSettingsRepository>()
            koin.get<PlanRemindersUseCase>()
            koin.get<PlanBellsUseCase>()
            koin.get<BuildWidgetSnapshotUseCase>()

            assertEquals(today, koin.get<GetCalendarDayUseCase>().invoke(today).getOrThrow().day.date)
            val grid = koin.get<ObserveMonthGridUseCase>().invoke(2026, 12, today).first()
            assertTrue(grid.cells.single { it.isToday }.day.date == today)
            assertEquals(listOf("van_khan_ram"), koin.get<SearchPrayersUseCase>().invoke("rằm").getOrThrow().map { it.id })
        } finally {
            app.close()
        }
    }
}
