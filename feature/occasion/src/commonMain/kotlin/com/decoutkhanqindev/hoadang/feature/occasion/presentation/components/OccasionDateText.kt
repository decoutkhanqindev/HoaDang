package com.decoutkhanqindev.hoadang.feature.occasion.presentation.components

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_date_lunar
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_date_solar
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_date_term
import org.jetbrains.compose.resources.stringResource

@Composable
fun occasionDateText(
    lunarDate: String?,
    solarTermName: String?,
    solarDayMonth: String?,
): String? = when {
    lunarDate != null -> stringResource(Res.string.occasion_date_lunar, lunarDate).replaceFirstChar { it.uppercase() }
    solarTermName != null -> stringResource(Res.string.occasion_date_term, solarTermName)
    solarDayMonth != null -> stringResource(Res.string.occasion_date_solar, solarDayMonth)
    else -> null
}
