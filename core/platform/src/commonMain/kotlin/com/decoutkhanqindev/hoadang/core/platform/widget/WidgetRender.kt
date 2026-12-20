package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.common.anniversaryTitle
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayMonth
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.chiName
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetCountdown
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.datetime.LocalDate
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
        val TYPES = listOf(TYPE_DAY_SMALL, TYPE_DAY_WIDE, TYPE_MONTH, TYPE_COUNTDOWN)
        const val WIDE_MODE_QUOTE = "quote"
        const val BACKGROUND_GLASS = "glass"
        const val FULL_MOON_DAY = 15
        const val COUNTDOWN_MEMORIAL = "memorial"
        const val COUNTDOWN_FESTIVAL = "festival"
        const val COUNTDOWN_MOON_NEW = "moon_new"
        const val COUNTDOWN_MOON_FULL = "moon_full"
        const val COUNTDOWN_EVENT = "event"
        val DEFAULT_STYLE = WidgetStyle(
            background = BACKGROUND_GLASS,
            opacity = 0.6f,
            textColor = "system",
            textSize = "large",
            isEventLineVisible = true,
        )
        val TEXT_SCALES = mapOf("normal" to 1f, "large" to 1.15f, "xlarge" to 1.3f)

        fun fillAlpha(background: String, opacity: Float): Float =
            if (background == BACKGROUND_GLASS) 0.75f + opacity * 0.25f else opacity
    }
}

data class WidgetRenderStyle(
    val background: String,
    val opacity: Float,
    val textColor: String,
    val textScale: Float,
    val isEventLineVisible: Boolean,
    val isQuoteLine: Boolean,
) {
    val fillAlpha: Float get() = WidgetRender.fillAlpha(background, opacity)
}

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
    val hasAnniversary: Boolean,
)

data class WidgetCountdownRender(
    val kind: String,
    val title: String,
    val daysLeft: Int,
    val lunarDate: String?,
    val solarDate: String,
)

fun WidgetSnapshot.toWidgetRender(type: String, date: LocalDate = today): WidgetRender {
    val day = days.firstOrNull { it.day.date == date } ?: days.firstOrNull()
    return WidgetRender(
        style = widgetStyle(type),
        day = day?.toRender(this, date),
        month = months.find { it.isMonthOf(date) }?.toRender(date),
        countdown = countdown?.takeIf { date <= it.date }?.toRender(this, date),
    )
}

fun WidgetSnapshot.widgetStyle(type: String): WidgetRenderStyle {
    val style = settings.styles[type] ?: WidgetRender.DEFAULT_STYLE
    return WidgetRenderStyle(
        background = style.background,
        opacity = style.opacity.coerceIn(0f, 1f),
        textColor = style.textColor,
        textScale = WidgetRender.TEXT_SCALES[style.textSize] ?: 1f,
        isEventLineVisible = style.isEventLineVisible,
        isQuoteLine = settings.wideMode == WidgetRender.WIDE_MODE_QUOTE,
    )
}

fun WidgetSnapshot.widgetDates(): List<LocalDate> =
    days.map { it.day.date }.filter { date -> date >= today && months.any { it.isMonthOf(date) } }

private fun MonthGrid.isMonthOf(date: LocalDate): Boolean = year == date.year && month == date.month.number

private fun WidgetDay.toRender(snapshot: WidgetSnapshot, date: LocalDate): WidgetDayRender {
    val nextItem = items.firstOrNull { date.daysUntil(it.date) >= 0 }
    return WidgetDayRender(
        weekday = weekdayName(day.date),
        solarDay = day.date.day.toString(),
        month = day.date.month.number,
        year = day.date.year,
        lunarDate = lunarDateText(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
        lunarDayMonth = lunarDayMonth(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
        yearCanChi = canChiName(day.yearCanChi),
        dayCanChi = canChiName(day.dayCanChi),
        goodHours = goodHours.map(::chiName),
        quote = quote?.text,
        eventLine = nextItem?.let {
            val title = if (it.kind == UpcomingKind.ANNIVERSARY) anniversaryTitle(it.title) else it.title
            "${daysLeft(date.daysUntil(it.date))} · $title"
        },
    )
}

private fun MonthGrid.toRender(date: LocalDate): WidgetMonthRender = WidgetMonthRender(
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
            isToday = cell.day.date == date,
            isMoonDay = lunar.day == 1 || lunar.day == WidgetRender.FULL_MOON_DAY,
            hasMark = cell.hasAnniversary || cell.hasOccasion,
            hasAnniversary = cell.hasAnniversary,
        )
    },
)

private fun WidgetCountdown.toRender(snapshot: WidgetSnapshot, date: LocalDate): WidgetCountdownRender {
    val lunar = snapshot.days.firstOrNull { it.day.date == this.date }?.day?.lunar
    val daysRemaining = date.daysUntil(this.date)
    return WidgetCountdownRender(
        kind = when (target) {
            is NotificationTarget.Memorial -> WidgetRender.COUNTDOWN_MEMORIAL
            is NotificationTarget.Festival -> WidgetRender.COUNTDOWN_FESTIVAL
            is NotificationTarget.Prayer -> if (lunar?.day == WidgetRender.FULL_MOON_DAY) WidgetRender.COUNTDOWN_MOON_FULL else WidgetRender.COUNTDOWN_MOON_NEW
            is NotificationTarget.PersonalEvent -> WidgetRender.COUNTDOWN_EVENT
        },
        title = title,
        daysLeft = daysRemaining,
        lunarDate = lunar?.let { lunarDayMonth(it.day, it.month, it.isLeapMonth) },
        solarDate = "${weekdayName(this.date)} ${dayMonth(this.date)}",
    )
}
