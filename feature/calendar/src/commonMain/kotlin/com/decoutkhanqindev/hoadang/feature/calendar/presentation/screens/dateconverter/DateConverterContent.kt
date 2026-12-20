package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFact
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import org.jetbrains.compose.resources.painterResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertDirectionValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.ConvertResultUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter.LunarInputUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_create_event
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_create_memorial
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_day
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_day_can_chi
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_error_leap
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_error_length
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_error_tet
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_leap
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_leap_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_leap_none
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_lunar_input
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_lunar_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_lunar_result
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_lunar_tab
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_month_can_chi
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_pick_last_day
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_solar_input
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_solar_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_solar_result
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_solar_tab
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_converter_solar_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_date_converter
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_month_label
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_picker_year_label
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringResource

@Composable
fun DateConverterContent(
    state: DateConverterState,
    onIntent: (DateConverterIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val isSolar = state.direction == ConvertDirectionValue.SOLAR_TO_LUNAR

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, top = 62.dp, end = 16.dp, bottom = 24.dp),
        ) {
            AppSegmentedTabs(
                options = listOf(stringResource(Res.string.calendar_converter_solar_tab), stringResource(Res.string.calendar_converter_lunar_tab)),
                selectedIndex = if (isSolar) 0 else 1,
                onSelect = { index ->
                    onIntent(
                        DateConverterIntent.SelectDirection(
                            if (index == 0) ConvertDirectionValue.SOLAR_TO_LUNAR else ConvertDirectionValue.LUNAR_TO_SOLAR,
                        ),
                    )
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isSolar) {
                state.solarInput?.let { SolarInputCard(date = it, onIntent = onIntent) }
            } else {
                LunarInputCard(
                    input = state.lunarInput,
                    yearLabels = state.lunarYearLabels,
                    hasError = state.error is ConvertErrorUiModel.DateNotExisting,
                    onIntent = onIntent,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            when {
                state.error != null -> ErrorCard(error = state.error, onIntent = onIntent)
                state.result != null -> ResultCard(result = state.result, isSolar = isSolar)
            }
            Spacer(modifier = Modifier.height(18.dp))
            AppPrimaryButton(
                text = stringResource(Res.string.calendar_converter_create_memorial),
                onClick = { onIntent(DateConverterIntent.NavigateToDeceasedForm) },
                modifier = Modifier.fillMaxWidth(),
                colorIcon = DesignRes.drawable.hd_portrait,
                isEnabled = state.canCreate,
            )
            Spacer(modifier = Modifier.height(10.dp))
            AppSecondaryButton(
                text = stringResource(Res.string.calendar_converter_create_event),
                onClick = { onIntent(DateConverterIntent.NavigateToEventForm) },
                modifier = Modifier.fillMaxWidth(),
                icon = DesignRes.drawable.ic_calendar_plus,
                isEnabled = state.canCreate,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.calendar_date_converter),
            onNavigateBack = { onIntent(DateConverterIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
    }
}

@Composable
private fun SolarInputCard(
    date: LocalDate,
    onIntent: (DateConverterIntent) -> Unit,
) {
    InputCard(label = stringResource(Res.string.calendar_converter_solar_input)) {
        AppDateWheel(
            columns = listOf(
                AppWheelColumn(
                    items = (1..31).map { it.toString() },
                    selectedIndex = date.day - 1,
                    label = stringResource(Res.string.calendar_converter_day),
                    width = 72.dp,
                ),
                AppWheelColumn(
                    items = (1..12).map { stringResource(Res.string.calendar_picker_month, it) },
                    selectedIndex = date.month.number - 1,
                    label = stringResource(Res.string.calendar_picker_month_label),
                    width = 106.dp,
                ),
                AppWheelColumn(
                    items = remember { (MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR).map { it.toString() } },
                    selectedIndex = date.year - MonthGridUiModel.FIRST_YEAR,
                    label = stringResource(Res.string.calendar_picker_year_label),
                    width = 112.dp,
                ),
            ),
            onSelect = { column, index ->
                val day = if (column == 0) index + 1 else date.day
                val month = if (column == 1) index + 1 else date.month.number
                val year = if (column == 2) index + MonthGridUiModel.FIRST_YEAR else date.year
                onIntent(DateConverterIntent.ChangeSolarDate(day, month, year))
            },
        )
    }
}

@Composable
private fun LunarInputCard(
    input: LunarInputUiModel,
    yearLabels: List<String>,
    hasError: Boolean,
    onIntent: (DateConverterIntent) -> Unit,
) {
    InputCard(label = stringResource(Res.string.calendar_converter_lunar_input)) {
        AppDateWheel(
            columns = listOf(
                AppWheelColumn(
                    items = (1..30).map { it.toString() },
                    selectedIndex = input.day - 1,
                    label = stringResource(Res.string.calendar_converter_day),
                    width = 44.dp,
                    isInvalid = hasError,
                ),
                AppWheelColumn(
                    items = (1..12).map { lunarMonthName(it, false) },
                    selectedIndex = input.month - 1,
                    label = stringResource(Res.string.calendar_picker_month_label),
                    width = 106.dp,
                ),
                AppWheelColumn(
                    items = yearLabels,
                    selectedIndex = input.year - MonthGridUiModel.FIRST_YEAR,
                    label = stringResource(Res.string.calendar_picker_year_label),
                    width = 140.dp,
                ),
            ),
            onSelect = { column, index ->
                val day = if (column == 0) index + 1 else input.day
                val month = if (column == 1) index + 1 else input.month
                val year = if (column == 2) index + MonthGridUiModel.FIRST_YEAR else input.year
                onIntent(DateConverterIntent.ChangeLunarDate(day, month, year))
            },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .bottomDivider(),
        )
        AppSwitchRow(
            title = stringResource(Res.string.calendar_converter_leap),
            subtitle = input.yearLeapMonth?.let { stringResource(Res.string.calendar_converter_leap_month, input.yearCanChi, it) }
                ?: stringResource(Res.string.calendar_converter_leap_none, input.yearCanChi),
            isChecked = input.isLeapMonth,
            onCheckedChange = { onIntent(DateConverterIntent.ToggleLeapMonth(it)) },
            isEnabled = input.canToggleLeapMonth,
            hasDivider = false,
        )
    }
}

@Composable
private fun InputCard(
    label: String,
    content: @Composable () -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp)) {
            BasicText(
                text = label.uppercase(),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .semantics { heading() },
                color = { c.goldText },
                style = Eyebrow,
            )
            content()
        }
    }
}

@Composable
private fun ResultCard(
    result: ConvertResultUiModel,
    isSolar: Boolean,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(17.dp)) {
            BasicText(
                text = stringResource(if (isSolar) Res.string.calendar_converter_lunar_result else Res.string.calendar_converter_solar_result)
                    .uppercase(),
                color = { c.goldText },
                style = Eyebrow,
            )
            BasicText(
                text = if (isSolar) {
                    result.lunarDateText
                } else {
                    stringResource(Res.string.calendar_converter_solar_title, result.solar.day, result.solar.month.number, result.solar.year)
                },
                color = { if (isSolar) c.accentRedDeep else c.primaryDeep },
                style = DisplayMedium,
            )
            BasicText(
                text = if (isSolar) {
                    stringResource(Res.string.calendar_converter_lunar_line, result.yearCanChi, result.weekdayName)
                } else {
                    stringResource(Res.string.calendar_converter_solar_line, result.weekdayName, result.lunarDayName, result.lunarMonthName)
                },
                color = { c.textBody },
                style = BodyLargeSemiBold,
            )
            Row(
                modifier = Modifier.padding(top = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AppFact(label = stringResource(Res.string.calendar_converter_day_can_chi), value = result.dayCanChi, modifier = Modifier.weight(1f))
                AppFact(label = stringResource(Res.string.calendar_converter_month_can_chi), value = result.monthCanChi, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ErrorCard(
    error: ConvertErrorUiModel,
    onIntent: (DateConverterIntent) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
        tint = AppGlassTint.RED,
    ) {
        Column(
            modifier = Modifier.padding(
                start = 17.dp,
                top = 17.dp,
                end = 17.dp,
                bottom = if (error is ConvertErrorUiModel.DateNotExisting) 12.dp else 17.dp,
            ),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(DesignRes.drawable.ic_info),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(c.accentRedDeep),
                )
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = when (error) {
                            is ConvertErrorUiModel.DateNotExisting -> stringResource(
                                Res.string.calendar_converter_error_length,
                                error.monthName.replaceFirstChar { it.uppercase() },
                                error.yearCanChi,
                                error.monthLength,
                            )
                            is ConvertErrorUiModel.LeapMonthNotInYear -> stringResource(
                                Res.string.calendar_converter_error_leap,
                                error.yearCanChi,
                                error.month,
                            )
                        },
                        color = { c.accentRedDeep },
                        style = BodyLargeBold,
                    )
                    if (error is ConvertErrorUiModel.DateNotExisting && error.isLastMonthOfYear && error.lastDaySolar != null) {
                        BasicText(
                            text = stringResource(
                                Res.string.calendar_converter_error_tet,
                                error.monthLength,
                                error.lastDayWeekdayName,
                                solarDate(error.lastDaySolar),
                            ),
                            modifier = Modifier.padding(top = 4.dp),
                            color = { c.textBody },
                            style = BodyMedium,
                        )
                    }
                }
            }
            if (error is ConvertErrorUiModel.DateNotExisting) {
                    AppTextButton(
                        text = stringResource(Res.string.calendar_converter_pick_last_day, error.monthLength, error.monthName),
                        onClick = { onIntent(DateConverterIntent.SelectLastDayOfMonth) },
                        trailingIcon = DesignRes.drawable.ic_caret_right,
                    )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterSolarPreview() {
    Theme {
        DateConverterContent(state = DateConverterPreviewData.solar(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterLunarPreview() {
    Theme {
        DateConverterContent(state = DateConverterPreviewData.lunar(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterErrorPreview() {
    Theme {
        DateConverterContent(state = DateConverterPreviewData.error(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun DateConverterLargeFontPreview() {
    Theme {
        DateConverterContent(state = DateConverterPreviewData.solar(), onIntent = {})
    }
}
