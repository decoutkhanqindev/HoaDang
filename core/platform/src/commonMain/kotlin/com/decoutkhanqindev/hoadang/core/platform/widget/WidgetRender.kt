package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayMonth
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.chiName
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetCountdown
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number

data class WidgetRender(
    val style: WidgetRenderStyle,
    val day: WidgetDayRender?,
    val month: WidgetMonthRender?,
    val countdown: WidgetCountdownRender?,
) {
    companion object {
        const val TYPE_DAY_SMALL = "day_small"
        const val TYPE_DAY_WIDE = "day_wide"
        const val TYPE_MONTH = "month"
        const val TYPE_COUNTDOWN = "countdown"
        const val WIDE_MODE_QUOTE = "quote"
        const val FULL_MOON_DAY = 15
        val DEFAULT_STYLE = WidgetStyle(
            background = "glass",
            opacity = 0.6f,
            textColor = "system",
            textSize = "large",
            isEventLineVisible = true,
        )
        val TEXT_SCALES = mapOf("normal" to 1f, "large" to 1.15f, "xlarge" to 1.3f)
    }
}

data class WidgetRenderStyle(
    val background: String,
    val opacity: Float,
    val textColor: String,
    val textScale: Float,
    val isEventLineVisible: Boolean,
    val isQuoteLine: Boolean,
)

data class WidgetDayRender(
    val weekday: String,
    val solarDay: String,
    val month: Int,
    val year: Int,
    val lunarDate: String,
    val lunarDayMonth: String,
    val yearCanChi: String,
    val dayCanChi: String,
    val goodHours: List<String>,
    val quote: String?,
    val eventLine: String?,
)

data class WidgetMonthRender(
    val month: Int,
    val year: Int,
    val lunarMonths: String,
    val yearCanChi: String,
    val weeks: Int,
    val cells: List<WidgetCellRender>,
)

data class WidgetCellRender(
    val solarDay: String,
    val lunarDay: String,
    val isInMonth: Boolean,
    val isToday: Boolean,
    val isMoonDay: Boolean,
    val hasMark: Boolean,
)

data class WidgetCountdownRender(
    val title: String,
    val daysLeft: Int,
    val lunarDate: String?,
    val solarDate: String,
)

fun WidgetSnapshot.toWidgetRender(type: String): WidgetRender {
    val style = settings.styles[type] ?: WidgetRender.DEFAULT_STYLE
    val today = days.firstOrNull { it.day.date == today } ?: days.firstOrNull()
    return WidgetRender(
        style = WidgetRenderStyle(
            background = style.background,
            opacity = style.opacity.coerceIn(0f, 1f),
            textColor = style.textColor,
            textScale = WidgetRender.TEXT_SCALES[style.textSize] ?: 1f,
            isEventLineVisible = style.isEventLineVisible,
            isQuoteLine = settings.wideMode == WidgetRender.WIDE_MODE_QUOTE,
        ),
        day = today?.toRender(this),
        month = months.firstOrNull()?.toRender(),
        countdown = countdown?.toRender(this),
    )
}

private fun WidgetDay.toRender(snapshot: WidgetSnapshot): WidgetDayRender {
    val date = day.date
    val nextItem = items.firstOrNull { snapshot.today.daysUntil(it.date) >= 0 }
    return WidgetDayRender(
        weekday = weekdayName(date),
        solarDay = date.day.toString(),
        month = date.month.number,
        year = date.year,
        lunarDate = lunarDateText(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
        lunarDayMonth = lunarDayMonth(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
        yearCanChi = canChiName(day.yearCanChi),
        dayCanChi = canChiName(day.dayCanChi),
        goodHours = goodHours.map(::chiName),
        quote = quote?.text,
        eventLine = nextItem?.let { "${daysLeft(snapshot.today.daysUntil(it.date))} · ${it.title}" },
    )
}

private fun MonthGrid.toRender(): WidgetMonthRender = WidgetMonthRender(
    month = month,
    year = year,
    lunarMonths = lunarMonths.joinToString("–") { it.month.toString() },
    yearCanChi = cells.firstOrNull { it.isInMonth }?.day?.yearCanChi?.let(::canChiName).orEmpty(),
    weeks = weeks,
    cells = cells.map { cell ->
        val lunar = cell.day.lunar
        WidgetCellRender(
            solarDay = cell.day.date.day.toString(),
            lunarDay = if (lunar.day == 1) "${lunar.day}/${lunar.month}" else lunar.day.toString(),
            isInMonth = cell.isInMonth,
            isToday = cell.isToday,
            isMoonDay = lunar.day == 1 || lunar.day == WidgetRender.FULL_MOON_DAY,
            hasMark = cell.hasAnniversary || cell.hasOccasion,
        )
    },
)

private fun WidgetCountdown.toRender(snapshot: WidgetSnapshot): WidgetCountdownRender {
    val lunar = snapshot.days.firstOrNull { it.day.date == date }?.day?.lunar
    return WidgetCountdownRender(
        title = title,
        daysLeft = daysLeft,
        lunarDate = lunar?.let { lunarDayMonth(it.day, it.month, it.isLeapMonth) },
        solarDate = "${weekdayName(date)} ${dayMonth(date)}",
    )
}
