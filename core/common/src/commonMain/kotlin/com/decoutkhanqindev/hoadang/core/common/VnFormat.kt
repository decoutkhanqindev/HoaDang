package com.decoutkhanqindev.hoadang.core.common

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlin.math.abs

private val WEEKDAY_NAMES = listOf("Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")

private val WEEKDAY_SHORTS = listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")

private fun LocalDate.weekdayIndex(): Int = dayOfWeek.isoDayNumber % 7

fun weekdayName(date: LocalDate): String = WEEKDAY_NAMES[date.weekdayIndex()]

fun weekdayShort(date: LocalDate): String = WEEKDAY_SHORTS[date.weekdayIndex()]

fun solarDate(date: LocalDate): String = "${dayMonth(date)}/${date.year}"

fun solarDateWithWeekday(date: LocalDate): String = "${weekdayName(date)}, ${solarDate(date)}"

fun dayMonth(date: LocalDate): String = "${date.day}/${date.month.number}"

fun dayMonthName(date: LocalDate): String = "${date.day} tháng ${date.month.number}"

fun monthYearTitle(year: Int, month: Int): String = "Tháng $month · $year"

fun count(n: Int): String {
    val grouped = abs(n.toLong()).toString().reversed().chunked(3).joinToString(".").reversed()
    return if (n < 0) "-$grouped" else grouped
}

fun decimal(x: Double, digits: Int): String {
    var scale = 1L
    repeat(digits) { scale *= 10 }
    val scaled = (abs(x) * scale + 0.5).toLong()
    val sign = if (x < 0 && scaled != 0L) "-" else ""
    val whole = scaled / scale
    if (digits == 0) return "$sign$whole"
    val fraction = (scaled % scale).toString().padStart(digits, '0')
    return "$sign$whole,$fraction"
}

fun minutesLong(min: Int): String {
    val hours = min / 60
    val mins = min % 60
    return when {
        hours == 0 -> "$mins phút"
        mins == 0 -> "$hours giờ"
        else -> "$hours giờ $mins phút"
    }
}

fun daysLeft(n: Int): String = when (n) {
    0 -> "Hôm nay"
    1 -> "Ngày mai"
    else -> "còn $n ngày"
}

fun anniversaryTitle(name: String): String = "Giỗ $name"

fun time24(time: LocalTime): String =
    "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"

fun timeShort(time: LocalTime): String = "${time.hour}:${time.minute.toString().padStart(2, '0')}"

fun timerText(totalSeconds: Int): String = "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"

fun lunarDayName(day: Int): String = when (day) {
    15 -> "rằm"
    in 1..10 -> "mùng $day"
    else -> day.toString()
}

fun lunarMonthName(month: Int, isLeap: Boolean): String {
    val name = when (month) {
        1 -> "tháng Giêng"
        12 -> "tháng Chạp"
        else -> "tháng $month"
    }
    return if (isLeap) "$name nhuận" else name
}

fun lunarDayMonth(day: Int, month: Int, isLeap: Boolean): String =
    if (isLeap) "$day/$month nhuận" else "$day/$month"

fun lunarDateText(day: Int, month: Int, isLeap: Boolean): String {
    val dayText = if (day == 1) "mùng 1" else day.toString()
    return "$dayText ${lunarMonthName(month, isLeap)}"
}
