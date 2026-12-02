package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_tray
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_magnifying_glass
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape12dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHighlightUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalRowUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res as OccasionRes
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_row_days_left
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_empty_festivals
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_error
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_highlight_chip
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_highlight_today
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_highlight_tomorrow
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_retry
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_search
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_shopping
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_tabs_festivals
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_tabs_prayers
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_title
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_upcoming_title
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_year_title
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_row_past
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_row_past
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun FestivalsContent(
    state: FestivalsState,
    onIntent: (FestivalsIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 214.dp,
                redY = 96.dp,
                redSize = 200.dp,
                blueX = (-120).dp,
                blueY = 566.dp,
                blueSize = 250.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
        ) {
            AppSegmentedTabs(
                options = listOf(
                    stringResource(OccasionRes.string.occasion_tabs_festivals),
                    stringResource(OccasionRes.string.occasion_tabs_prayers),
                ),
                selectedIndex = 0,
                onSelect = { index -> if (index == 1) onIntent(FestivalsIntent.NavigateToPrayers) },
            )

            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onRetry = { onIntent(FestivalsIntent.Retry) })
                else -> {
                    if (state.upcoming.isNotEmpty()) {
                        SectionTitle(text = stringResource(OccasionRes.string.occasion_upcoming_title))
                        UpcomingHighlights(
                            highlights = state.upcoming,
                            onFestivalClick = { onIntent(FestivalsIntent.NavigateToFestival(it.occasionId)) },
                            onPrayerClick = { highlight ->
                                highlight.prayerId?.let { prayerId ->
                                    onIntent(FestivalsIntent.NavigateToPrayer(prayerId, highlight.date))
                                }
                            },
                        )
                    }
                    if (state.yearRows.isNotEmpty()) {
                        SectionTitle(text = stringResource(OccasionRes.string.occasion_year_title))
                        YearRows(
                            rows = state.yearRows,
                            onClick = { onIntent(FestivalsIntent.NavigateToFestival(it.occasionId)) },
                        )
                    }
                    if (state.upcoming.isEmpty() && state.yearRows.isEmpty()) {
                        AppEmptyState(
                            title = stringResource(OccasionRes.string.occasion_empty_festivals),
                            text = "",
                        )
                    }
                }
            }
        }

        FestivalsTopBar(isScrolled = isScrolled, onIntent = onIntent)
    }
}

@Composable
private fun FestivalsTopBar(
    isScrolled: Boolean,
    onIntent: (FestivalsIntent) -> Unit,
) {
    AppTopBar(
        title = stringResource(OccasionRes.string.occasion_title),
        isLarge = true,
        isScrolled = isScrolled,
    ) {
        AppIconButton(
            icon = DesignRes.drawable.ic_magnifying_glass,
            contentDescription = stringResource(OccasionRes.string.occasion_search),
            onClick = { onIntent(FestivalsIntent.NavigateToPrayerSearch) },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalAppColors.current
    BasicText(
        text = text,
        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
        color = { c.textPrimary },
        style = TitleLarge,
    )
}

@Composable
private fun UpcomingHighlights(
    highlights: List<FestivalHighlightUiModel>,
    onFestivalClick: (FestivalHighlightUiModel) -> Unit,
    onPrayerClick: (FestivalHighlightUiModel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        highlights.forEach { highlight ->
            UpcomingHighlightCard(
                highlight = highlight,
                onFestivalClick = { onFestivalClick(highlight) },
                onPrayerClick = { onPrayerClick(highlight) },
            )
        }
    }
}

@Composable
private fun UpcomingHighlightCard(
    highlight: FestivalHighlightUiModel,
    onFestivalClick: () -> Unit,
    onPrayerClick: () -> Unit,
) {
    val c = LocalAppColors.current
    val chipText = when (highlight.daysLeft) {
        0 -> stringResource(OccasionRes.string.occasion_highlight_today)
        1 -> stringResource(OccasionRes.string.occasion_highlight_tomorrow)
        else -> stringResource(OccasionRes.string.occasion_highlight_chip, highlight.daysLeft)
    }

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
        tint = AppGlassTint.RED,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppSeal(size = 76.dp, tint = AppGlassTint.RED) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BasicText(
                            text = highlight.lunarDay.toString(),
                            color = { c.accentRedDeep },
                            style = Number44,
                        )
                        BasicText(
                            text = highlight.lunarMonthName,
                            color = { c.accentRedDeep },
                            style = LabelSmallBold,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    BasicText(
                        text = chipText.uppercase(),
                        color = { c.accentRedDeep },
                        style = LabelMediumSemiBold,
                    )
                    BasicText(text = highlight.name, color = { c.textPrimary }, style = HeadlineSmall)
                    BasicText(
                        text = highlight.summary,
                        color = { c.textMuted },
                        style = BodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                highlight.prayerId?.let {
                    AppPrimaryButton(
                        text = stringResource(OccasionRes.string.occasion_tabs_prayers),
                        onClick = onPrayerClick,
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        icon = DesignRes.drawable.ic_hd_scroll,
                    )
                }
                AppSecondaryButton(
                    text = stringResource(OccasionRes.string.occasion_shopping),
                    onClick = onFestivalClick,
                    modifier = Modifier.weight(1f),
                    height = 46.dp,
                    icon = DesignRes.drawable.ic_hd_tray,
                )
            }
        }
    }
}

@Composable
private fun YearRows(
    rows: List<FestivalRowUiModel>,
    onClick: (FestivalRowUiModel) -> Unit,
) {
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            rows.forEachIndexed { index, row ->
                YearRowItem(
                    row = row,
                    onClick = { onClick(row) },
                    hasDivider = index < rows.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun YearRowItem(
    row: FestivalRowUiModel,
    onClick: () -> Unit,
    hasDivider: Boolean,
) {
    val c = LocalAppColors.current
    val text = stringResource(
        OccasionRes.string.occasion_row_days_left,
        row.lunarDateText ?: row.solarTermName ?: "",
        daysLeft(row.daysLeft),
    )
    val description = "${row.name}, ${row.weekdayShort} ${row.day}/${row.month}, $text"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .onClick(shape = RoundedCornerShape20dp, action = onClick)
            .semantics {
                role = Role.Button
                contentDescription = description
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = row.weekdayShort,
                color = { if (row.isPast) c.textFaint else c.textMuted },
                style = LabelSmallBold,
            )
            BasicText(
                text = row.day.toString(),
                color = { if (row.isPast) c.textFaint else c.primaryDeep },
                style = Number26,
            )
            BasicText(
                text = "th ${row.month}",
                color = { if (row.isPast) c.textFaint else c.textMuted },
                style = LabelSmallBold,
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            BasicText(
                text = row.name,
                color = { if (row.isPast) c.textMuted else c.textPrimary },
                style = BodyLargeBold,
            )
            BasicText(
                text = if (row.isPast) stringResource(OccasionRes.string.occasion_row_past, text) else text,
                color = { c.textMuted },
                style = BodySmall,
            )
        }
        Spacer(
            modifier = Modifier
                .padding(end = 10.dp)
                .size(18.dp)
                .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textFaint },
        )
    }
    if (hasDivider) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(start = 58.dp),
        )
    }
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(177.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
    }
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(
                text = stringResource(OccasionRes.string.occasion_error),
                color = { c.textPrimary },
                style = BodyLargeBold,
            )
            AppTextButton(
                text = stringResource(OccasionRes.string.occasion_retry),
                onClick = onRetry,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalsContentPreview() {
    Theme(isDark = false) {
        FestivalsContent(
            state = previewFestivalsState(),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalsContentDarkPreview() {
    Theme(isDark = true) {
        FestivalsContent(
            state = previewFestivalsState(),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun FestivalsContentLargeFontPreview() {
    Theme(isDark = false) {
        FestivalsContent(
            state = previewFestivalsState(),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 320)
@Composable
private fun FestivalsContentNarrowPreview() {
    Theme(isDark = false) {
        FestivalsContent(
            state = previewFestivalsState(name = "Tết Nguyên Đán Việt Nam rất dài"),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalsContentLoadingPreview() {
    Theme(isDark = false) {
        FestivalsContent(state = FestivalsState(isLoading = true), onIntent = {})
    }
}

private fun previewFestivalsState(name: String = "Mùng 1 tháng 11"): FestivalsState {
    return FestivalsState(
        isLoading = false,
        upcoming = listOf(
            FestivalHighlightUiModel(
                occasionId = "mung1",
                name = name,
                summary = "Văn khấn mùng 1, sắm lễ hương hoa, trầu cau",
                date = kotlinx.datetime.LocalDate(2026, 12, 9),
                weekdayName = "Thứ Tư",
                dayMonth = "9/12",
                daysLeft = 1,
                lunarDay = 1,
                lunarMonthName = "tháng 11",
                prayerId = "p_mung1",
            ),
        ),
        yearRows = listOf(
            FestivalRowUiModel(
                occasionId = "ram",
                name = "Rằm tháng 11",
                date = kotlinx.datetime.LocalDate(2026, 12, 23),
                weekdayShort = "T4",
                day = 23,
                month = 12,
                lunarDateText = "15 tháng 11 âm",
                solarTermName = null,
                daysLeft = 15,
                isPast = false,
            ),
            FestivalRowUiModel(
                occasionId = "tet_ong_tao",
                name = "Tết ông Công ông Táo",
                date = kotlinx.datetime.LocalDate(2027, 1, 30),
                weekdayShort = "T7",
                day = 30,
                month = 1,
                lunarDateText = "23 tháng Chạp âm",
                solarTermName = null,
                daysLeft = 53,
                isPast = false,
            ),
        ),
    )
}
