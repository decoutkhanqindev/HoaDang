package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBadge
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFoldRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number23
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidayRowUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidaySubtitleValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_day_off
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_day_off_count
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_days_left
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_error
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_lunar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_missing_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_passed
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_past
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_past_count
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_solar_term
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_source
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays_upcoming
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_retry
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info

@Composable
fun HolidaysContent(
    state: HolidaysState,
    onIntent: (HolidaysIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val isScrolled by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }
    val c = LocalAppColors.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(redX = 238.dp, redY = 612.dp, redSize = 190.dp, blueX = (-130).dp, blueY = 300.dp, blueSize = 240.dp),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f),
            contentPadding = PaddingValues(start = 16.dp, top = statusBar + 58.dp, end = 16.dp, bottom = navigationBar + 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                state.isLoading -> item(key = "loading", contentType = "loading") {
                    AppGlass(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape20dp,
                    ) {}
                }
                state.hasError -> item(key = "error", contentType = "error") {
                    ErrorCard(onRetry = { onIntent(HolidaysIntent.Retry) })
                }
                else -> {
                    item(key = "source", contentType = "source") { SourceNote(state = state) }
                    item(key = "upcoming", contentType = "title") {
                        BasicText(
                            text = stringResource(Res.string.calendar_holidays_upcoming),
                            color = { c.textPrimary },
                            style = TitleLarge,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    state.groups.forEach { group ->
                        item(key = group.key, contentType = "month") {
                            AppSectionLabel(
                                text = stringResource(Res.string.calendar_holidays_month, group.month, group.year),
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                            )
                        }
                        items(items = group.rows, key = { it.key }, contentType = { "row" }) { row ->
                            HolidayRow(row = row, colors = c, onIntent = onIntent)
                        }
                    }
                    if (state.pastRows.isNotEmpty()) {
                        item(key = "past", contentType = "fold") {
                            AppFoldRow(
                                title = stringResource(Res.string.calendar_holidays_past, state.currentYear),
                                subtitle = stringResource(Res.string.calendar_holidays_past_count, state.pastRows.size),
                                isExpanded = state.isPastExpanded,
                                onToggle = { onIntent(HolidaysIntent.TogglePastHolidays(!state.isPastExpanded)) },
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        if (state.isPastExpanded) {
                            items(items = state.pastRows, key = { "past_${it.key}" }, contentType = { "row" }) { row ->
                                HolidayRow(row = row, colors = c, onIntent = onIntent)
                            }
                        }
                    }
                }
            }
        }
        AppTopBar(
            title = stringResource(Res.string.calendar_holidays_title),
            onNavigateBack = { onIntent(HolidaysIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
    }
}

@Composable
private fun SourceNote(state: HolidaysState) {
    val c = LocalAppColors.current
    val updated = state.updatedAt?.let { solarDate(it) }.orEmpty()
    val missing = state.yearsWithoutDayOffData.joinToString(", ")

    Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(DesignRes.drawable.ic_info),
            contentDescription = null,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
            colorFilter = ColorFilter.tint(c.textMuted),
        )
        Column {
            BasicText(
                text = stringResource(Res.string.calendar_holidays_source, updated),
                color = { c.textMuted },
                style = BodySmall,
            )
            if (missing.isNotEmpty()) {
                BasicText(
                    text = stringResource(Res.string.calendar_holidays_missing_year, missing),
                    color = { c.textMuted },
                    style = BodySmall,
                )
            }
        }
    }
}

@Composable
private fun HolidayRow(
    row: HolidayRowUiModel,
    colors: AppColors,
    onIntent: (HolidaysIntent) -> Unit,
) {
    val c = colors
    val titleColor = if (row.isPast) c.textMuted else c.textPrimary
    val occasionId = row.occasionId

    AppGlass(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (occasionId != null) {
                    Modifier
                        .onClick(shape = RoundedCornerShape20dp) { onIntent(HolidaysIntent.NavigateToFestival(occasionId)) }
                        .semantics(mergeDescendants = true) { role = Role.Button }
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape20dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.width(44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(text = row.weekdayShort, color = { c.textMuted }, style = LabelMediumBold)
                BasicText(
                    text = row.day.toString(),
                    color = { if (row.isPast) c.textMuted else c.primaryDeep },
                    style = Number23.copy(textAlign = TextAlign.Center),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                BasicText(text = row.title, color = { titleColor }, style = BodyLargeBold)
                BasicText(text = rowSubtitle(row), color = { c.textMuted }, style = BodySmall)
            }
            if (row.isDayOff) {
                AppBadge(text = stringResource(Res.string.calendar_holidays_day_off), tint = AppGlassTint.RED)
            }
            if (occasionId != null) {
                Image(
                    painter = painterResource(DesignRes.drawable.ic_caret_right),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(c.textMuted),
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current

    AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
        Column(
            modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(text = stringResource(Res.string.calendar_holidays_error), color = { c.textPrimary }, style = BodyMediumBold)
            AppTextButton(text = stringResource(Res.string.calendar_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun rowSubtitle(row: HolidayRowUiModel): String {
    val left = if (row.isPast) {
        stringResource(Res.string.calendar_holidays_passed)
    } else {
        stringResource(Res.string.calendar_holidays_days_left, row.daysLeft)
    }
    val withDayOff = row.dayOffCount?.let { stringResource(Res.string.calendar_holidays_day_off_count, it, left) } ?: left
    return when (row.subtitle) {
        HolidaySubtitleValue.LUNAR -> stringResource(
            Res.string.calendar_holidays_lunar,
            row.lunarDateText.replaceFirstChar { it.uppercase() },
            withDayOff,
        )
        HolidaySubtitleValue.SOLAR_TERM -> stringResource(Res.string.calendar_holidays_solar_term, row.solarTermName.orEmpty(), withDayOff)
        HolidaySubtitleValue.NONE -> withDayOff
    }
}

@Preview(widthDp = 360, heightDp = 1200)
@Composable
private fun HolidaysContentPreview() {
    Theme(isDark = false) {
        HolidaysContent(state = HolidaysPreviewData.state(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1200)
@Composable
private fun HolidaysContentExpandedPreview() {
    Theme(isDark = true) {
        HolidaysContent(state = HolidaysPreviewData.state().copy(isPastExpanded = true), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 2000, fontScale = 2f)
@Composable
private fun HolidaysContentLargeFontPreview() {
    Theme(isDark = false) {
        HolidaysContent(state = HolidaysPreviewData.state(), onIntent = {})
    }
}
