package com.decoutkhanqindev.hoadang.feature.today

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetMoonDayPrayerUseCase
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.DayPeriodValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.HourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toCurrentHourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailIntent
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_saved
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class DayDetailViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private fun detailTest(
        dateIso: String,
        now: String = "2026-12-08T05:30",
        almanacRules: AlmanacRules = FakeCalendarRepository.ALMANAC_RULES,
        block: suspend TestScope.(DayDetailViewModel, FakeAnalytics) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val analytics = FakeAnalytics()
            val viewModel = DayDetailViewModel(
                dateIso = dateIso,
                getCalendarDayUseCase = GetCalendarDayUseCase(
                    FakeCalendarRepository().apply { this.almanacRules = almanacRules },
                    FakeContentRepository(),
                ),
                getMoonDayPrayerUseCase = GetMoonDayPrayerUseCase(FakeOccasionRepository()),
                analytics = analytics,
                clock = FixedClock(LocalDateTime.parse(now).toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            runCurrent()
            block(viewModel, analytics)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `F01-10 the ram day offers the ram prayer`() = detailTest("2026-12-23") { viewModel, _ ->
        assertEquals(PrayerShortcutUiModel("p_ram", isFullMoon = true), viewModel.state.value.prayerShortcut)
    }

    @Test
    fun `mung 1 offers the mung 1 prayer`() = detailTest("2026-12-09") { viewModel, _ ->
        assertEquals(PrayerShortcutUiModel("p_mung1", isFullMoon = false), viewModel.state.value.prayerShortcut)
    }

    @Test
    fun `F01-10 an ordinary day keeps the day and good hours and leaves the missing rules empty`() =
        detailTest(
            "2026-12-08",
            almanacRules = AlmanacRules(version = 1, goodHoursByDayChi = FakeCalendarRepository.ALMANAC_RULES.goodHoursByDayChi),
        ) { viewModel, _ ->
            val state = viewModel.state.value

            assertFalse(state.isLoading)
            assertNull(state.prayerShortcut)
            assertEquals("30 tháng 10 năm Bính Ngọ", state.header?.lunarFull)
            assertEquals("Bính Ngọ", state.header?.yearCanChi)
            assertEquals(
                listOf(HourUiModel(2, "Dần", "3–5 giờ"), HourUiModel(4, "Thìn", "7–9 giờ"), HourUiModel(5, "Tỵ", "9–11 giờ")),
                state.goodHours,
            )
            assertTrue(state.goodFor.isEmpty() && state.avoidFor.isEmpty() && state.clashingAges.isEmpty())
            assertTrue(state.goodStars.isEmpty() && state.badStars.isEmpty())
            assertNull(state.header?.deityName)
            assertNull(state.header?.officerName)
        }

    @Test
    fun `F01 8 December 2026 shows Tu Menh truc Dinh sao Duc and the clashing ages`() =
        detailTest("2026-12-08") { viewModel, _ ->
            val state = viewModel.state.value

            assertEquals("Tư Mệnh", state.header?.deityName)
            assertEquals(true, state.header?.isAuspiciousDay)
            assertEquals("Định", state.header?.officerName)
            assertEquals(listOf("Giao dịch", "Buôn bán"), state.goodFor)
            assertEquals(listOf("Kiện tụng"), state.avoidFor)
            assertTrue(state.goodStars.isEmpty())
            assertEquals(listOf("Dực Hỏa Xà"), state.badStars)
            assertEquals(listOf("Canh Tuất", "Nhâm Tuất"), state.clashingAges)
        }

    @Test
    fun `today shows the current hour as Mao in the morning`() = detailTest("2026-12-08") { viewModel, _ ->
        val state = viewModel.state.value

        assertTrue(state.header?.isToday == true)
        assertEquals(Chi.CAT.ordinal, state.currentHour?.index)
        assertEquals("5–7 giờ", state.currentHour?.range)
        assertEquals(DayPeriodValue.MORNING, state.currentHour?.period)
    }

    @Test
    fun `the detail keeps the opened date in its state`() = detailTest("2026-12-23") { viewModel, _ ->
        assertEquals(LocalDate(2026, 12, 23), viewModel.state.value.date)
    }

    @Test
    fun `another day has no current hour`() = detailTest("2026-12-23") { viewModel, _ ->
        assertFalse(viewModel.state.value.header?.isToday == true)
        assertNull(viewModel.state.value.currentHour)
    }

    @Test
    fun `F01-18 opening the detail sends one day_view from detail`() = detailTest("2026-12-23") { _, analytics ->
        assertEquals(
            listOf("day_view" to mapOf<String, Any?>("source" to "detail", "offset_days" to 15)),
            analytics.events,
        )
    }

    @Test
    fun `an invalid date shows the error without a day_view`() = detailTest("2026-13-40") { viewModel, analytics ->
        assertTrue(viewModel.state.value.hasError)
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun `buttons send the matching navigation`() = detailTest("2026-12-23") { viewModel, _ ->
        val effects = mutableListOf<DayDetailEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }

        viewModel.onIntent(DayDetailIntent.OpenPrayer)
        viewModel.onIntent(DayDetailIntent.NavigateToEventForm)
        viewModel.onIntent(DayDetailIntent.NavigateBack)
        runCurrent()

        assertEquals(
            listOf(
                DayDetailEffect.NavigateToPrayer("p_ram", "2026-12-23"),
                DayDetailEffect.NavigateToEventForm("2026-12-23"),
                DayDetailEffect.NavigateBack,
            ),
            effects,
        )
    }

    @Test
    fun `saving the day image from the detail closes the sheet and shows the result`() =
        detailTest("2026-12-23") { viewModel, analytics ->
            val effects = mutableListOf<DayDetailEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }

            viewModel.onIntent(DayDetailIntent.ShowShareDay)
            viewModel.onIntent(DayDetailIntent.SaveImage)
            runCurrent()
            assertTrue(viewModel.state.value.isPreparingImage)

            viewModel.onIntent(DayDetailIntent.SaveImageResult(isSuccess = true))
            runCurrent()

            assertFalse(viewModel.state.value.showShareDay)
            assertFalse(viewModel.state.value.isPreparingImage)
            assertEquals(
                listOf(DayDetailEffect.SaveImage, DayDetailEffect.ShowMessage(Res.string.today_image_saved)),
                effects,
            )
            assertEquals("share_day" to mapOf<String, Any?>("kind" to "day", "action" to "save"), analytics.events.last())
            assertEquals("Thứ Tư, 23/12/2026", viewModel.state.value.leaf?.shareDate)
        }

    @Test
    fun `each hour falls in its part of the day`() {
        assertEquals(DayPeriodValue.NIGHT, Chi.RAT.toCurrentHourUiModel().period)
        assertEquals(DayPeriodValue.NIGHT, Chi.TIGER.toCurrentHourUiModel().period)
        assertEquals(DayPeriodValue.MORNING, Chi.SNAKE.toCurrentHourUiModel().period)
        assertEquals(DayPeriodValue.NOON, Chi.HORSE.toCurrentHourUiModel().period)
        assertEquals(DayPeriodValue.AFTERNOON, Chi.ROOSTER.toCurrentHourUiModel().period)
        assertEquals(DayPeriodValue.EVENING, Chi.PIG.toCurrentHourUiModel().period)
    }
}
