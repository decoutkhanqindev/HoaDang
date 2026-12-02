package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.components

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.LunarMonthUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_lunar_months
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_lunar_one_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_lunar_two_years
import org.jetbrains.compose.resources.stringResource

@Composable
fun lunarMonthsText(months: List<LunarMonthUiModel>): String {
    val first = months.firstOrNull() ?: return ""
    val last = months.last()
    return when {
        months.size == 1 -> stringResource(
            Res.string.calendar_lunar_one_month,
            first.monthName.replaceFirstChar { it.uppercase() },
            first.yearCanChi,
        )
        first.yearCanChi == last.yearCanChi -> stringResource(
            Res.string.calendar_lunar_months,
            months.dropLast(1).joinToString(", ") { it.shortName },
            last.shortName,
            first.yearCanChi,
        )
        else -> stringResource(
            Res.string.calendar_lunar_two_years,
            first.monthName.replaceFirstChar { it.uppercase() },
            first.yearCanChi,
            last.monthName,
            last.yearCanChi,
        )
    }
}
