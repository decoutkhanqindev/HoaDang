package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarNamesTest {
    @Test
    fun `canChiName joins the can and chi names`() {
        assertEquals("Bính Thìn", canChiName(CanChi(Can.BINH, Chi.DRAGON)))
        assertEquals("Ất Sửu", canChiName(CanChi(Can.AT, Chi.OX)))
    }

    @Test
    fun `chiName tells the rat from the snake`() {
        assertEquals("Tý", chiName(Chi.RAT))
        assertEquals("Tỵ", chiName(Chi.SNAKE))
        assertEquals("Mão", chiName(Chi.CAT))
    }

    @Test
    fun `solarTermName uses the Vietnamese term name`() {
        assertEquals("Đại tuyết", solarTermName(SolarTerm.DAI_TUYET))
        assertEquals("Xuân phân", solarTermName(SolarTerm.XUAN_PHAN))
        assertEquals("Kinh trập", solarTermName(SolarTerm.KINH_TRAP))
    }

    @Test
    fun `chiHourRange covers the two hours of the chi`() {
        assertEquals("3–5 giờ", chiHourRange(Chi.TIGER))
        assertEquals("23–1 giờ", chiHourRange(Chi.RAT))
        assertEquals("21–23 giờ", chiHourRange(Chi.PIG))
    }

    @Test
    fun `lunarFull writes the lunar date and the year can chi`() {
        assertEquals("8 tháng 11 năm Mậu Dần", lunarFull(LunarDate(8, 11, 1998, false), LunarCalendar.yearCanChi(1998)))
        assertEquals("mùng 1 tháng Giêng năm Bính Ngọ", lunarFull(LunarDate(1, 1, 2026, false), LunarCalendar.yearCanChi(2026)))
        assertEquals("8 tháng 4 nhuận năm Canh Tý", lunarFull(LunarDate(8, 4, 2020, true), LunarCalendar.yearCanChi(2020)))
    }

    @Test
    fun `lunarFullSpoken names mung 1 and ram the way a prayer reads`() {
        assertEquals("mùng 1 tháng 11 năm Bính Ngọ", lunarFullSpoken(LunarDate(1, 11, 2026, false), LunarCalendar.yearCanChi(2026)))
        assertEquals("rằm tháng 11 năm Bính Ngọ", lunarFullSpoken(LunarDate(15, 11, 2026, false), LunarCalendar.yearCanChi(2026)))
    }
}
