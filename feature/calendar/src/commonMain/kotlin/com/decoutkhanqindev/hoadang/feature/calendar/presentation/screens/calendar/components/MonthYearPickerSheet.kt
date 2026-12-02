package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarPickerState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_current
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_done
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_lunar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month_label
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_year_label
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MonthYearPickerSheet(
    picker: CalendarPickerState,
    onIntent: (CalendarIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val years = remember { (MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR).map { it.toString() } }

    AppSheet(
        isVisible = picker.showMonthYearPicker,
        onDismissRequest = { onIntent(CalendarIntent.Picker.DismissMonthYearPicker) },
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.calendar_picker_title),
            actionLabel = stringResource(Res.string.calendar_picker_done),
            onAction = { onIntent(CalendarIntent.Picker.ConfirmMonthYear) },
        )
        AppDateWheel(
            columns = listOf(
                AppWheelColumn(
                    items = (1..12).map { stringResource(Res.string.calendar_picker_month, it) },
                    selectedIndex = picker.month - 1,
                    label = stringResource(Res.string.calendar_picker_month_label),
                    width = 120.dp,
                ),
                AppWheelColumn(
                    items = years,
                    selectedIndex = picker.year - MonthGridUiModel.FIRST_YEAR,
                    label = stringResource(Res.string.calendar_picker_year_label),
                    width = 96.dp,
                ),
            ),
            onSelect = { column, index ->
                onIntent(
                    if (column == 0) {
                        CalendarIntent.Picker.ChangePickerMonth(index + 1)
                    } else {
                        CalendarIntent.Picker.ChangePickerYear(index + MonthGridUiModel.FIRST_YEAR)
                    },
                )
            },
            modifier = Modifier.padding(top = 8.dp),
        )
        if (picker.lunarMonths.isNotEmpty()) {
            BasicText(
                text = stringResource(
                    Res.string.calendar_picker_lunar,
                    picker.month,
                    picker.year,
                    lunarMonthsText(picker.lunarMonths).replaceFirstChar { it.lowercase() },
                ),
                color = { c.textMuted },
                style = BodySmall.copy(textAlign = TextAlign.Center),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 8.dp, end = 24.dp),
            )
        }
        AppTextButton(
            text = stringResource(Res.string.calendar_picker_current),
            onClick = { onIntent(CalendarIntent.Picker.SelectCurrentMonth) },
            leadingIcon = DesignRes.drawable.ic_calendar_check,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp, bottom = 16.dp),
        )
    }
}
