package com.decoutkhanqindev.hoadang.core.domain.calendar

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName

private val CAN_NAMES = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")

private val CHI_NAMES = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

private val SOLAR_TERM_NAMES = listOf(
    "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng", "Hạ chí", "Tiểu thử", "Đại thử",
    "Lập thu", "Xử thử", "Bạch lộ", "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
    "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập",
)

fun chiName(chi: Chi): String = CHI_NAMES[chi.ordinal]

fun canChiName(canChi: CanChi): String = "${CAN_NAMES[canChi.can.ordinal]} ${chiName(canChi.chi)}"

fun solarTermName(term: SolarTerm): String = SOLAR_TERM_NAMES[term.ordinal]

fun chiHourRange(chi: Chi): String {
    val startHour = (chi.ordinal * 2 + 23) % 24
    return "$startHour–${(startHour + 2) % 24} giờ"
}

fun lunarFull(lunar: LunarDate, yearCanChi: CanChi): String =
    "${lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth)} năm ${canChiName(yearCanChi)}"

fun lunarFullSpoken(lunar: LunarDate, yearCanChi: CanChi): String =
    "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)} năm ${canChiName(yearCanChi)}"
