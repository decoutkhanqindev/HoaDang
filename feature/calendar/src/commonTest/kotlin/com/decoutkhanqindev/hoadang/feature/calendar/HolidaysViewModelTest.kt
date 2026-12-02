package com.decoutkhanqindev.hoadang.feature.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetHolidaysUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidaySubtitleValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.HolidaysViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HolidaysViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private fun occasion(id: String, name: String, rule: OccasionDateRule) = Occasion(
        id = id,
        name = name,
        category = "Tết",
        rule = rule,
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true,
    )

    private val occasions = listOf(
        occasion("tet_nguyen_dan", "Tết Nguyên Đán", OccasionDateRule.LunarYearly(1, 1)),
        occasion("thanh_minh", "Thanh minh, tảo mộ", OccasionDateRule.SolarTermDay(SolarTerm.THANH_MINH)),
    )

    private val holidays = listOf(
        Holiday("Tết Dương lịch", LocalDate(2027, 1, 1), LocalDate(2027, 1, 1), isDayOff = true, source = ""),
        Holiday("Tết Nguyên Đán", LocalDate(2027, 2, 5), LocalDate(2027, 2, 9), isDayOff = true, source = ""),
        Holiday("Quốc khánh", LocalDate(2026, 9, 2), LocalDate(2026, 9, 2), isDayOff = true, source = ""),
    )

    private fun holidaysTest(today: String, block: suspend TestScope.(HolidaysViewModel, List<HolidaysEffect>) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val occasionRepository = FakeOccasionRepository(occasions)
            val contentRepository = FakeContentRepository(holidayList = holidays, holidayYears = listOf(2026, 2027))
            val viewModel = HolidaysViewModel(
                getHolidaysUseCase = GetHolidaysUseCase(occasionRepository, contentRepository),
                getContentInfoUseCase = GetContentInfoUseCase(contentRepository),
                clock = FixedClock(LocalDateTime.parse(today).toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<HolidaysEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            advanceUntilIdle()
            block(viewModel, effects)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `F02-11 rows are grouped by month and the new year day has no occasion page`() =
        holidaysTest("2026-12-08T06:30") { viewModel, _ ->
            val state = viewModel.state.value
            val newYear = state.groups.first().rows.first()

            assertEquals(2027 to 1, state.groups.first().year to state.groups.first().month)
            assertEquals("Tết Dương lịch", newYear.title)
            assertNull(newYear.occasionId)
            assertEquals(HolidaySubtitleValue.NONE, newYear.subtitle)
            assertTrue(newYear.isDayOff)
            val tet = state.groups.flatMap { it.rows }.single { it.occasionId == "tet_nguyen_dan" }
            assertEquals(HolidaySubtitleValue.LUNAR, tet.subtitle)
            assertEquals(5, tet.dayOffCount)
            assertEquals(HolidaySubtitleValue.SOLAR_TERM, state.groups.flatMap { it.rows }.single { it.occasionId == "thanh_minh" }.subtitle)
            assertEquals(LocalDate(2026, 12, 1), state.updatedAt)
            assertTrue(state.yearsWithoutDayOffData.isEmpty())
            assertTrue(state.pastRows.any { it.title == "Quốc khánh" })
        }

    @Test
    fun `F02-11 a later today shows 2028 as a year without day off data`() =
        holidaysTest("2027-03-01T06:30") { viewModel, _ ->
            assertEquals(listOf(2028), viewModel.state.value.yearsWithoutDayOffData)
        }

    @Test
    fun `the past fold opens and only occasion rows open a page`() = holidaysTest("2026-12-08T06:30") { viewModel, effects ->
        viewModel.onIntent(HolidaysIntent.TogglePastHolidays(isExpanded = true))
        viewModel.onIntent(HolidaysIntent.NavigateToFestival("tet_nguyen_dan"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isPastExpanded)
        assertEquals(listOf<HolidaysEffect>(HolidaysEffect.NavigateToFestival("tet_nguyen_dan")), effects)
    }
}
