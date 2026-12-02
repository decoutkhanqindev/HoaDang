package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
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
        LotusBackdrop(
            spot = LotusSpot(redX = 238.dp, redY = 612.dp, redSize = 190.dp, blueX = (-130).dp, blueY = 300.dp, blueSize = 240.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
            when {
                state.error != null -> ErrorCard(error = state.error, onIntent = onIntent)
                state.result != null -> ResultCard(result = state.result, isSolar = isSolar)
            }
            AppPrimaryButton(
                text = stringResource(Res.string.calendar_converter_create_memorial),
                onClick = { onIntent(DateConverterIntent.NavigateToDeceasedForm) },
                isEnabled = state.canCreate,
                modifier = Modifier.fillMaxWidth(),
            )
            AppSecondaryButton(
                text = stringResource(Res.string.calendar_converter_create_event),
                onClick = { onIntent(DateConverterIntent.NavigateToEventForm) },
                isEnabled = state.canCreate,
                modifier = Modifier.fillMaxWidth(),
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
                    width = 60.dp,
                ),
                AppWheelColumn(
                    items = (1..12).map { stringResource(Res.string.calendar_picker_month, it) },
                    selectedIndex = date.month.number - 1,
                    label = stringResource(Res.string.calendar_picker_month_label),
                    width = 112.dp,
                ),
                AppWheelColumn(
                    items = remember { (MonthGridUiModel.FIRST_YEAR..MonthGridUiModel.LAST_YEAR).map { it.toString() } },
                    selectedIndex = date.year - MonthGridUiModel.FIRST_YEAR,
                    label = stringResource(Res.string.calendar_picker_year_label),
                    width = 84.dp,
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
                    width = 56.dp,
                    isInvalid = hasError,
                ),
                AppWheelColumn(
                    items = (1..12).map { lunarMonthName(it, false) },
                    selectedIndex = input.month - 1,
                    label = stringResource(Res.string.calendar_picker_month_label),
                    width = 110.dp,
                ),
                AppWheelColumn(
                    items = yearLabels,
                    selectedIndex = input.year - MonthGridUiModel.FIRST_YEAR,
                    label = stringResource(Res.string.calendar_picker_year_label),
                    width = 132.dp,
                ),
            ),
            onSelect = { column, index ->
                val day = if (column == 0) index + 1 else input.day
                val month = if (column == 1) index + 1 else input.month
                val year = if (column == 2) index + MonthGridUiModel.FIRST_YEAR else input.year
                onIntent(DateConverterIntent.ChangeLunarDate(day, month, year))
            },
        )
        AppSwitchRow(
            title = stringResource(Res.string.calendar_converter_leap),
            subtitle = input.yearLeapMonth?.let { stringResource(Res.string.calendar_converter_leap_month, input.yearCanChi, it) }
                ?: stringResource(Res.string.calendar_converter_leap_none, input.yearCanChi),
            isChecked = input.isLeapMonth,
            onCheckedChange = { onIntent(DateConverterIntent.ToggleLeapMonth(it)) },
            isEnabled = input.canToggleLeapMonth,
            hasDivider = false,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun InputCard(
    label: String,
    content: @Composable () -> Unit,
) {
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)) {
            AppSectionLabel(text = label, modifier = Modifier.padding(horizontal = 16.dp))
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
        tint = AppGlassTint.PRIMARY,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AppSectionLabel(
                text = stringResource(if (isSolar) Res.string.calendar_converter_lunar_result else Res.string.calendar_converter_solar_result),
            )
            BasicText(
                text = if (isSolar) {
                    result.lunarDateText.replaceFirstChar { it.uppercase() }
                } else {
                    stringResource(Res.string.calendar_converter_solar_title, result.solar.day, result.solar.month.number, result.solar.year)
                },
                color = { c.primaryDeep },
                style = HeadlineLarge,
            )
            BasicText(
                text = if (isSolar) {
                    stringResource(Res.string.calendar_converter_lunar_line, result.yearCanChi, result.weekdayName)
                } else {
                    stringResource(Res.string.calendar_converter_solar_line, result.weekdayName, result.lunarDayName, result.lunarMonthName)
                },
                color = { c.textBody },
                style = BodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CanChiBox(label = stringResource(Res.string.calendar_converter_day_can_chi), value = result.dayCanChi, modifier = Modifier.weight(1f))
                CanChiBox(label = stringResource(Res.string.calendar_converter_month_can_chi), value = result.monthCanChi, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CanChiBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(modifier = modifier, shape = RoundedCornerShape14dp, isBlurred = false) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            BasicText(text = label, color = { c.textMuted }, style = LabelMediumBold)
            BasicText(text = value, color = { c.textPrimary }, style = BodyLargeBold)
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
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            when (error) {
                is ConvertErrorUiModel.DateNotExisting -> {
                    BasicText(
                        text = stringResource(
                            Res.string.calendar_converter_error_length,
                            error.monthName.replaceFirstChar { it.uppercase() },
                            error.yearCanChi,
                            error.monthLength,
                        ),
                        color = { c.accentRedDeep },
                        style = BodyMediumBold,
                    )
                    if (error.isLastMonthOfYear && error.lastDaySolar != null) {
                        BasicText(
                            text = stringResource(
                                Res.string.calendar_converter_error_tet,
                                error.monthLength,
                                error.lastDayWeekdayName,
                                solarDate(error.lastDaySolar),
                            ),
                            color = { c.textBody },
                            style = BodyMedium,
                        )
                    }
                    AppTextButton(
                        text = stringResource(Res.string.calendar_converter_pick_last_day, error.monthLength, error.monthName),
                        onClick = { onIntent(DateConverterIntent.SelectLastDayOfMonth) },
                    )
                }
                is ConvertErrorUiModel.LeapMonthNotInYear -> BasicText(
                    text = stringResource(Res.string.calendar_converter_error_leap, error.yearCanChi, error.month),
                    color = { c.accentRedDeep },
                    style = BodyMediumBold,
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterSolarPreview() {
    Theme(isDark = false) {
        DateConverterContent(state = DateConverterPreviewData.solar(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterLunarPreview() {
    Theme(isDark = false) {
        DateConverterContent(state = DateConverterPreviewData.lunar(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun DateConverterErrorPreview() {
    Theme(isDark = false) {
        DateConverterContent(state = DateConverterPreviewData.error(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun DateConverterLargeFontPreview() {
    Theme(isDark = false) {
        DateConverterContent(state = DateConverterPreviewData.solar(), onIntent = {})
    }
}
