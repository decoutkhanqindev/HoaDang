package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding

import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetCountdownRender
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender

data class WidgetSampleUiModel(
    val weekday: String,
    val solarDay: String,
    val month: Int,
    val year: Int,
    val lunarDate: String,
    val lunarDayMonth: String,
    val yearCanChi: String,
    val dayCanChi: String,
    val goodHours: List<String>,
    val countdown: CountdownSampleUiModel?,
)

data class CountdownSampleUiModel(
    val kind: String,
    val title: String,
    val daysLeft: Int,
    val lunarDate: String?,
    val solarDate: String,
)

fun WidgetRender.toWidgetSampleUiModel(): WidgetSampleUiModel? {
    val day = day ?: return null
    return WidgetSampleUiModel(
        weekday = day.weekday.uppercase(),
        solarDay = day.solarDay,
        month = day.month,
        year = day.year,
        lunarDate = day.lunarDate,
        lunarDayMonth = day.lunarDayMonth,
        yearCanChi = day.yearCanChi,
        dayCanChi = day.dayCanChi,
        goodHours = day.goodHours,
        countdown = countdown?.toCountdownSampleUiModel(),
    )
}

private fun WidgetCountdownRender.toCountdownSampleUiModel(): CountdownSampleUiModel = CountdownSampleUiModel(
    kind = kind,
    title = title.uppercase(),
    daysLeft = daysLeft,
    lunarDate = lunarDate,
    solarDate = solarDate,
)
