package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDatePickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridCell
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.datepicker.PickerLunarMonthUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_cell
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_leap_month
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_lunar_subtitle
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_lunar_title
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_months
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_selected
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_solar_subtitle
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_solar_subtitle_two_years
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_picker_solar_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun DatePickerSheet(
    isVisible: Boolean,
    picker: DatePickerUiModel,
    onIntent: (PrayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cells = picker.cells.map { cell ->
        AppMonthGridCell(
            primary = cell.primary,
            secondary = cell.secondary,
            isSecondaryAccent = cell.isSecondaryAccent,
            isInMonth = cell.isInMonth,
            isSunday = cell.isSunday,
            isFullMoon = cell.isFullMoon,
            isNewMoon = cell.isNewMoon,
            hasOccasion = cell.hasOccasion,
            hasAnniversary = cell.hasAnniversary,
            isDayOff = cell.isDayOff,
            contentDescription = stringResource(Res.string.prayer_picker_cell, cell.weekday, cell.solarText, cell.lunarText),
        )
    }

    AppDatePickerSheet(
        isVisible = isVisible,
        isLunar = picker.mode == DatePickerModeValue.LUNAR,
        onModeChange = { onIntent(PrayerIntent.Fill.ChangePickerMode(it)) },
        monthTitle = pickerTitle(picker),
        monthSubtitle = pickerSubtitle(picker),
        cells = cells,
        selectedIndex = picker.selectedIndex,
        onSelect = { index -> picker.cells.getOrNull(index)?.let { onIntent(PrayerIntent.Fill.SelectPickerDate(it.date)) } },
        selectedLine = stringResource(
            Res.string.prayer_picker_selected,
            picker.selectedSolar,
            picker.selectedLunar,
            picker.selectedLunarYear,
        ),
        onPreviousMonth = { onIntent(PrayerIntent.Fill.ChangePickerMonth(-1)) },
        onNextMonth = { onIntent(PrayerIntent.Fill.ChangePickerMonth(1)) },
        onToday = { onIntent(PrayerIntent.Fill.SelectPickerToday) },
        onConfirm = { onIntent(PrayerIntent.Fill.ConfirmPickerDate) },
        onDismiss = { onIntent(PrayerIntent.Fill.DismissDatePicker) },
        modifier = modifier,
        isPreviousEnabled = picker.isPreviousEnabled,
        isNextEnabled = picker.isNextEnabled,
    )
}

@Composable
private fun pickerTitle(picker: DatePickerUiModel): String = when (picker.mode) {
    DatePickerModeValue.SOLAR -> stringResource(Res.string.prayer_picker_solar_title, picker.displayMonth, picker.displayYear)
    DatePickerModeValue.LUNAR -> stringResource(
        Res.string.prayer_picker_lunar_title,
        lunarMonthLabel(picker.displayMonth, picker.isLeapMonth),
        picker.lunarYearName,
    )
}

@Composable
private fun pickerSubtitle(picker: DatePickerUiModel): String {
    if (picker.mode == DatePickerModeValue.LUNAR) {
        return stringResource(Res.string.prayer_picker_lunar_subtitle, picker.firstDayText, picker.lastDayText)
    }
    val groups = picker.lunarMonths.groupBy { it.yearName }.toList()
    val first = groups.firstOrNull() ?: return ""
    val last = groups.last()
    return if (groups.size == 1) {
        stringResource(Res.string.prayer_picker_solar_subtitle, monthsLabel(first.second), first.first)
    } else {
        stringResource(
            Res.string.prayer_picker_solar_subtitle_two_years,
            monthsLabel(first.second),
            first.first,
            monthsLabel(last.second),
            last.first,
        )
    }
}

@Composable
private fun monthsLabel(months: List<PickerLunarMonthUiModel>): String {
    val labels = months.map { lunarMonthLabel(it.month, it.isLeapMonth) }
    if (labels.size == 1) return labels.single()
    return stringResource(Res.string.prayer_picker_months, labels.dropLast(1).joinToString(", "), labels.last())
}

@Composable
private fun lunarMonthLabel(month: Int, isLeapMonth: Boolean): String =
    if (isLeapMonth) stringResource(Res.string.prayer_picker_leap_month, month) else month.toString()
