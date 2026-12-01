package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeCalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.model.LunarConversion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ConvertLunarToSolarUseCaseTest {
    private val calendarRepository = FakeCalendarRepository()
    private val useCase = ConvertLunarToSolarUseCase(calendarRepository)

    @Test
    fun `T6 LunarDate 30 12 2026 false returns DateNotExisting 29`() = runTest {
        val result = useCase(LunarDate(30, 12, 2026, false)).getOrThrow()
        assertIs<LunarConversion.DateNotExisting>(result)
        assertEquals(29, result.monthLength)
    }

    @Test
    fun `T6 LunarDate 1 4 2026 true returns LeapMonthNotInYear null`() = runTest {
        val result = useCase(LunarDate(1, 4, 2026, true)).getOrThrow()
        assertIs<LunarConversion.LeapMonthNotInYear>(result)
        assertEquals(null, result.leapMonth)
    }

    @Test
    fun `T6 LunarDate 1 5 2020 true returns LeapMonthNotInYear 4`() = runTest {
        val result = useCase(LunarDate(1, 5, 2020, true)).getOrThrow()
        assertIs<LunarConversion.LeapMonthNotInYear>(result)
        assertEquals(4, result.leapMonth)
    }

    @Test
    fun `T6 LunarDate 1 4 2020 true returns Found 2020-05-23`() = runTest {
        val result = useCase(LunarDate(1, 4, 2020, true)).getOrThrow()
        assertIs<LunarConversion.Found>(result)
        assertEquals(LocalDate(2020, 5, 23), result.day.date)
    }
}
