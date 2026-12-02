package com.decoutkhanqindev.hoadang.feature.calendar

import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.DateConverterViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterIntent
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class DateConverterViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private class Subject(
        val viewModel: DateConverterViewModel,
        val analytics: FakeAnalytics,
        val effects: List<DateConverterEffect>,
    )

    private fun converterTest(
        direction: String = "solar",
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val calendar = FakeCalendarRepository()
            val analytics = FakeAnalytics()
            val viewModel = DateConverterViewModel(
                direction = direction,
                convertSolarToLunarUseCase = ConvertSolarToLunarUseCase(calendar),
                convertLunarToSolarUseCase = ConvertLunarToSolarUseCase(calendar),
                analytics = analytics,
                clock = FixedClock(LocalDateTime.parse("2026-12-08T06:30").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<DateConverterEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            advanceUntilIdle()
            block(Subject(viewModel, analytics, effects))
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: DateConverterIntent) {
        subject.viewModel.onIntent(intent)
        advanceUntilIdle()
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `opening the screen converts today without an event`() = converterTest { subject ->
        assertEquals(LocalDate(2026, 12, 8), subject.state.solarInput)
        assertEquals("30 tháng 10", subject.state.result?.lunarDateText)
        assertTrue(subject.analytics.events.isEmpty())
    }

    @Test
    fun `F02-1 16 December 2026 is 8 of month 11 Binh Ngo on Giap Ty day`() = converterTest { subject ->
        send(subject, DateConverterIntent.ChangeSolarDate(16, 12, 2026))

        val result = subject.state.result
        assertEquals("8 tháng 11", result?.lunarDateText)
        assertEquals("Bính Ngọ", result?.yearCanChi)
        assertEquals("Giáp Tý", result?.dayCanChi)
        assertEquals("Canh Tý", result?.monthCanChi)
        assertEquals("Thứ Tư", result?.weekdayName)
    }

    @Test
    fun `F02-1 ram of the first month of Dinh Mui is 20 February 2027`() = converterTest(direction = "lunar") { subject ->
        send(subject, DateConverterIntent.ChangeLunarDate(15, 1, 2027))

        assertEquals(LocalDate(2027, 2, 20), subject.state.result?.solar)
        assertEquals("Thứ Bảy", subject.state.result?.weekdayName)
    }

    @Test
    fun `F02-1 day 1 of the leap month 6 of 2025 is 25 July 2025`() = converterTest(direction = "lunar") { subject ->
        send(subject, DateConverterIntent.ChangeLunarDate(1, 6, 2025))
        send(subject, DateConverterIntent.ToggleLeapMonth(isEnabled = true))

        assertTrue(subject.state.lunarInput.isLeapMonth)
        assertEquals(LocalDate(2025, 7, 25), subject.state.result?.solar)
    }

    @Test
    fun `F02-9 the leap switch turns itself off when the month changes`() = converterTest(direction = "lunar") { subject ->
        send(subject, DateConverterIntent.ChangeLunarDate(1, 6, 2025))
        assertTrue(subject.state.lunarInput.canToggleLeapMonth)
        send(subject, DateConverterIntent.ToggleLeapMonth(isEnabled = true))

        send(subject, DateConverterIntent.ChangeLunarDate(1, 7, 2025))

        assertFalse(subject.state.lunarInput.isLeapMonth)
        assertFalse(subject.state.lunarInput.canToggleLeapMonth)
        assertEquals(7, subject.state.result?.lunarMonth)
        assertFalse(subject.state.result?.isLeapMonth ?: true)
    }

    @Test
    fun `F02-10 day 30 of the last month of Binh Ngo does not exist and day 29 is the fix`() =
        converterTest(direction = "lunar") { subject ->
            send(subject, DateConverterIntent.ChangeLunarDate(30, 12, 2026))

            val error = subject.state.error as ConvertErrorUiModel.DateNotExisting
            assertEquals(29, error.monthLength)
            assertTrue(error.isLastMonthOfYear)
            assertEquals(LocalDate(2027, 2, 5), error.lastDaySolar)
            assertNull(subject.state.result)
            assertFalse(subject.state.canCreate)
            assertEquals(listOf<DateConverterEffect>(DateConverterEffect.RejectDate), subject.effects)

            send(subject, DateConverterIntent.SelectLastDayOfMonth)

            assertNull(subject.state.error)
            assertEquals(29, subject.state.lunarInput.day)
            assertEquals(LocalDate(2027, 2, 5), subject.state.result?.solar)
        }

    @Test
    fun `F02-10 31 February rolls back to the last day of February`() = converterTest { subject ->
        send(subject, DateConverterIntent.ChangeSolarDate(31, 2, 2027))

        assertEquals(LocalDate(2027, 2, 28), subject.state.solarInput)
    }

    @Test
    fun `switching direction keeps the same day`() = converterTest { subject ->
        send(subject, DateConverterIntent.ChangeSolarDate(16, 12, 2026))
        send(subject, DateConverterIntent.SelectDirection(ConvertDirectionValue.LUNAR_TO_SOLAR))

        assertEquals(8, subject.state.lunarInput.day)
        assertEquals(11, subject.state.lunarInput.month)
        assertEquals(LocalDate(2026, 12, 16), subject.state.result?.solar)
    }

    @Test
    fun `F02-20 three solar changes and one lunar change send one event per direction`() = converterTest { subject ->
        send(subject, DateConverterIntent.ChangeSolarDate(9, 12, 2026))
        send(subject, DateConverterIntent.ChangeSolarDate(10, 12, 2026))
        send(subject, DateConverterIntent.ChangeSolarDate(11, 12, 2026))
        send(subject, DateConverterIntent.SelectDirection(ConvertDirectionValue.LUNAR_TO_SOLAR))
        send(subject, DateConverterIntent.ChangeLunarDate(5, 11, 2026))

        assertEquals(
            listOf(
                "date_convert" to mapOf<String, Any?>("direction" to "solar"),
                "date_convert" to mapOf<String, Any?>("direction" to "lunar"),
            ),
            subject.analytics.events,
        )
    }

    @Test
    fun `F02-17 creating a memorial from 16 December passes 8 of month 11 Binh Ngo`() = converterTest { subject ->
        send(subject, DateConverterIntent.ChangeSolarDate(16, 12, 2026))
        send(subject, DateConverterIntent.NavigateToDeceasedForm)
        send(subject, DateConverterIntent.NavigateToEventForm)

        assertEquals(
            listOf(
                DateConverterEffect.NavigateToDeceasedForm(8, 11, 2026, false),
                DateConverterEffect.NavigateToEventForm("2026-12-16"),
            ),
            subject.effects,
        )
    }
}
