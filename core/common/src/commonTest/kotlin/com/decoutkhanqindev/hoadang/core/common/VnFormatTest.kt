package com.decoutkhanqindev.hoadang.core.common

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class VnFormatTest {
    @Test
    fun `weekdayName returns correct Vietnamese weekday name`() {
        assertEquals("Thứ Ba", weekdayName(LocalDate(2026, 12, 8)))
        assertEquals("Chủ Nhật", weekdayName(LocalDate(2026, 12, 13)))
        assertEquals("Thứ Sáu", weekdayName(LocalDate(2027, 1, 1)))
    }

    @Test
    fun `weekdayShort returns correct short weekday`() {
        assertEquals("T3", weekdayShort(LocalDate(2026, 12, 8)))
        assertEquals("CN", weekdayShort(LocalDate(2026, 12, 13)))
    }

    @Test
    fun `solarDate formats date correctly`() {
        assertEquals("8/12/2026", solarDate(LocalDate(2026, 12, 8)))
        assertEquals("1/1/2027", solarDate(LocalDate(2027, 1, 1)))
    }

    @Test
    fun `solarDateWithWeekday formats date with weekday`() {
        assertEquals("Thứ Ba, 8/12/2026", solarDateWithWeekday(LocalDate(2026, 12, 8)))
    }

    @Test
    fun `dayMonth formats day and month`() {
        assertEquals("16/12", dayMonth(LocalDate(2026, 12, 16)))
    }

    @Test
    fun `dayMonthName formats with month name`() {
        assertEquals("23 tháng 12", dayMonthName(LocalDate(2026, 12, 23)))
    }

    @Test
    fun `monthYearTitle formats month and year title`() {
        assertEquals("Tháng 12 · 2026", monthYearTitle(2026, 12))
    }

    @Test
    fun `count formats number with thousand separators`() {
        assertEquals("12.534", count(12534))
        assertEquals("1.234.567", count(1234567))
        assertEquals("123", count(123))
        assertEquals("0", count(0))
        assertEquals("-123", count(-123))
        assertEquals("-1.234", count(-1234))
    }

    @Test
    fun `decimal formats decimal with specified digits`() {
        assertEquals("1,0", decimal(1.0, 1))
        assertEquals("1,00", decimal(1.0, 2))
        assertEquals("3,14", decimal(3.14159, 2))
        assertEquals("2", decimal(2.0, 0))
        assertEquals("0,3", decimal(0.25, 1))
        assertEquals("12345678,9", decimal(12_345_678.9, 1))
        assertEquals("-1,5", decimal(-1.5, 1))
    }

    @Test
    fun `minutesLong formats minutes correctly`() {
        assertEquals("21 phút", minutesLong(21))
        assertEquals("1 giờ 52 phút", minutesLong(112))
        assertEquals("1 giờ", minutesLong(60))
    }

    @Test
    fun `daysLeft returns correct Vietnamese text`() {
        assertEquals("Hôm nay", daysLeft(0))
        assertEquals("Ngày mai", daysLeft(1))
        assertEquals("còn 8 ngày", daysLeft(8))
    }

    @Test
    fun `time24 formats time in 24-hour format`() {
        assertEquals("18:00", time24(LocalTime(18, 0)))
        assertEquals("09:05", time24(LocalTime(9, 5)))
    }

    @Test
    fun `timeShort keeps the hour without a leading zero`() {
        assertEquals("9:00", timeShort(LocalTime(9, 0)))
        assertEquals("18:05", timeShort(LocalTime(18, 5)))
    }

    @Test
    fun `timerText pads seconds but not minutes`() {
        assertEquals("14:32", timerText(872))
        assertEquals("0:05", timerText(5))
        assertEquals("120:00", timerText(7_200))
    }

    @Test
    fun `lunarDayName returns correct lunar day name`() {
        assertEquals("mùng 1", lunarDayName(1))
        assertEquals("mùng 10", lunarDayName(10))
        assertEquals("rằm", lunarDayName(15))
        assertEquals("23", lunarDayName(23))
    }

    @Test
    fun `lunarMonthName returns correct lunar month name`() {
        assertEquals("tháng Giêng", lunarMonthName(1, false))
        assertEquals("tháng Chạp", lunarMonthName(12, false))
        assertEquals("tháng 11", lunarMonthName(11, false))
        assertEquals("tháng 4 nhuận", lunarMonthName(4, true))
        assertEquals("tháng Giêng nhuận", lunarMonthName(1, true))
    }

    @Test
    fun `lunarDayMonth formats lunar day and month`() {
        assertEquals("30/10", lunarDayMonth(30, 10, false))
        assertEquals("30/10 nhuận", lunarDayMonth(30, 10, true))
    }

    @Test
    fun `lunarDateText formats complete lunar date text`() {
        assertEquals("30 tháng 10", lunarDateText(30, 10, false))
        assertEquals("mùng 1 tháng 11", lunarDateText(1, 11, false))
        assertEquals("15 tháng Giêng", lunarDateText(15, 1, false))
        assertEquals("23 tháng Chạp", lunarDateText(23, 12, false))
        assertEquals("10 tháng 4 nhuận", lunarDateText(10, 4, true))
        assertEquals("8 tháng 4 nhuận", lunarDateText(8, 4, true))
    }

    @Test
    fun `anniversaryTitle prefixes Giỗ before name`() {
        assertEquals("Giỗ bà nội", anniversaryTitle("bà nội"))
        assertEquals("Giỗ ông ngoại", anniversaryTitle("ông ngoại"))
        assertEquals("Giỗ Nguyễn Văn A", anniversaryTitle("Nguyễn Văn A"))
    }
}
