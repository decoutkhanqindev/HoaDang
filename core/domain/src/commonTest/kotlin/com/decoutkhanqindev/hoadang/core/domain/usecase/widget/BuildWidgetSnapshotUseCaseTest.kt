package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeCalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetCountdown
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BuildWidgetSnapshotUseCaseTest {
    private val today = LocalDate(2026, 12, 8)
    private val calendarRepository = FakeCalendarRepository()
    private val deceasedRepository = FakeDeceasedRepository().apply { setDeceased(listOf(SampleData.baNoi)) }
    private val personalEventRepository = FakePersonalEventRepository()
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    private val contentRepository = FakeContentRepository(holidaysByYear = SampleData.holidaysByYear)

    private fun useCase(countdownTarget: String) = BuildWidgetSnapshotUseCase(
        calendarRepository,
        deceasedRepository,
        occasionRepository,
        contentRepository,
        FakeWidgetSettingsRepository(WidgetSettings(emptyMap(), "calendar", countdownTarget)),
        ObserveDayItemsUseCase(deceasedRepository, personalEventRepository, occasionRepository, contentRepository),
        ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository),
    )

    private suspend fun countdownFor(target: String): WidgetCountdown? = useCase(target)(today).getOrThrow().countdown

    @Test
    fun `snapshot covers 60 days and this month and next month`() = runTest {
        val snapshot = useCase("auto")(today).getOrThrow()

        assertEquals(60, snapshot.days.size)
        assertEquals(today, snapshot.days.first().day.date)
        assertEquals(LunarDate(1, 11, 2026, false), snapshot.days[1].day.lunar)
        assertEquals(listOf(2026 to 12, 2027 to 1), snapshot.months.map { it.year to it.month })
        assertEquals(35, snapshot.months[0].cells.size)
    }

    @Test
    fun `auto countdown picks the nearest anniversary`() = runTest {
        assertEquals(
            WidgetCountdown("Nguyễn Thị Lan", LocalDate(2026, 12, 16), 8, NotificationTarget.Memorial(1)),
            countdownFor("auto"),
        )
    }

    @Test
    fun `moon day countdown points at tomorrow mung 1 prayer`() = runTest {
        assertEquals(
            WidgetCountdown(
                "mùng 1 tháng 11",
                LocalDate(2026, 12, 9),
                1,
                NotificationTarget.Prayer("p_mung1", LocalDate(2026, 12, 9)),
            ),
            countdownFor("moon_day"),
        )
    }

    @Test
    fun `occasion countdown and unknown targets`() = runTest {
        assertEquals(
            WidgetCountdown("Tết Nguyên Đán", LocalDate(2027, 2, 6), 60, NotificationTarget.Festival("tet")),
            countdownFor("occasion:tet"),
        )
        assertNull(countdownFor("deceased:99"))
        assertNull(countdownFor("other"))
    }
}
