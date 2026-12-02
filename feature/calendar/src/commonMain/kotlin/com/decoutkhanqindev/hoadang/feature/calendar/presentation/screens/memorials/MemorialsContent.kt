package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMemorialCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPortraitFrame
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_plus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.anniversaryKindLine
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.relationLabel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.EventStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.components.AddMemorialSheet
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_date_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_short
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_retry
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_tab_memorials
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_tab_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_deceased
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_event
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_card_description
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_deceased_section
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_empty_text
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_empty_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_error
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_event_lunar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_event_past
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_event_solar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_events_section
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_nearest_first
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MemorialsContent(
    state: MemorialsState,
    onIntent: (MemorialsIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    listState: LazyListState = rememberLazyListState(),
) {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    val bottomBarInset = LocalBottomBarInset.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val isScrolled by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 230.dp,
                redSize = 190.dp,
                blueX = (-120).dp,
                blueY = 470.dp,
                blueSize = 220.dp,
            ),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f),
            contentPadding = PaddingValues(start = 16.dp, top = topInset + 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "tabs", contentType = "tabs") {
                AppSegmentedTabs(
                    options = listOf(
                        stringResource(Res.string.calendar_tab_month),
                        stringResource(Res.string.calendar_tab_memorials),
                    ),
                    selectedIndex = 1,
                    onSelect = { index -> if (index == 0) onIntent(MemorialsIntent.NavigateToCalendar) },
                )
            }
            when {
                state.hasError -> item(key = "error", contentType = "error") {
                    ErrorCard(textColor = c.textPrimary, onRetry = { onIntent(MemorialsIntent.Retry) })
                }
                state.isLoading -> item(key = "loading", contentType = "loading") {
                    LoadingSkeleton(color = c.glass72, isShimmering = isShimmering)
                }
                state.memorials.isEmpty() && state.events.isEmpty() -> item(key = "empty", contentType = "empty") {
                    EmptyBlock(
                        hasEventButton = true,
                        sealColor = c.accentRedDeep,
                        onIntent = onIntent,
                        modifier = Modifier
                            .animateItem()
                            .padding(top = 26.dp),
                    )
                }
                else -> {
                    item(key = "deceased-header", contentType = "header") {
                        Row(
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .padding(start = 2.dp, top = 4.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionTitle(
                                text = stringResource(Res.string.memorials_deceased_section),
                                color = c.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (state.memorials.isNotEmpty()) {
                                BasicText(
                                    text = stringResource(Res.string.memorials_nearest_first),
                                    color = { c.textMuted },
                                    style = LabelLarge,
                                )
                            }
                        }
                    }
                    if (state.memorials.isEmpty()) {
                        item(key = "deceased-empty", contentType = "empty") {
                            EmptyBlock(
                                hasEventButton = false,
                                sealColor = c.accentRedDeep,
                                onIntent = onIntent,
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    items(
                        items = state.memorials,
                        key = { "d-${it.deceasedId}" },
                        contentType = { "memorial" },
                    ) { card ->
                        MemorialCard(
                            card = card,
                            onClick = { onIntent(MemorialsIntent.NavigateToMemorial(card.deceasedId)) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                    if (state.events.isNotEmpty()) {
                        item(key = "events-header", contentType = "header") {
                            SectionTitle(
                                text = stringResource(Res.string.memorials_events_section),
                                color = c.textPrimary,
                                modifier = Modifier
                                    .animateItem()
                                    .padding(start = 2.dp, top = 6.dp),
                            )
                        }
                        items(
                            items = state.events,
                            key = { "e-${it.eventId}" },
                            contentType = { "event" },
                        ) { event ->
                            EventStub(
                                event = event,
                                onClick = { onIntent(MemorialsIntent.NavigateToEventForm(event.eventId)) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
        AddMemorialSheet(isVisible = state.showAddSheet, onIntent = onIntent)
        AppTopBar(
            title = stringResource(Res.string.calendar_title),
            isLarge = true,
            isScrolled = isScrolled,
        ) {
            AppIconButton(
                icon = DesignRes.drawable.ic_plus,
                contentDescription = stringResource(Res.string.memorials_add),
                onClick = { onIntent(MemorialsIntent.ShowAddSheet) },
            )
        }
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomBarInset),
        )
    }
}

@Composable
private fun SectionTitle(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    BasicText(text = text, modifier = modifier, color = { color }, style = TitleLarge)
}

@Composable
private fun MemorialCard(
    card: MemorialCardUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val relation = relationLabel(card.relation, card.customRelation, card.fullName)
    val kindLine = anniversaryKindLine(card.kind, card.yearNumber)
    AppMemorialCard(
        relationLabel = relation,
        fullName = card.fullName,
        dateLine = stringResource(Res.string.calendar_memorial_date_line, card.lunarDayMonth, card.weekdayName, card.dayMonth),
        kindLine = kindLine,
        daysLeft = card.daysLeft.coerceAtLeast(0),
        photo = card.photo,
        contentDescription = stringResource(
            Res.string.memorials_card_description,
            relation,
            card.fullName,
            card.lunarDateText,
            card.weekdayName,
            card.dayMonthName,
            kindLine,
            daysLeft(card.daysLeft),
        ),
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun EventStub(
    event: EventStubUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = if (event.isPast) stringResource(Res.string.memorials_event_past) else daysLeft(event.daysLeft)
    AppDateStub(
        weekday = event.weekdayName.uppercase(),
        day = event.day.toString(),
        month = stringResource(Res.string.calendar_month_short, event.month),
        title = event.title,
        subtitle = stringResource(
            if (event.isLunar) Res.string.memorials_event_lunar else Res.string.memorials_event_solar,
            event.dateText,
            days,
        ),
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun EmptyBlock(
    hasEventButton: Boolean,
    sealColor: Color,
    onIntent: (MemorialsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape24dp,
    ) {
        AppEmptyState(
            title = stringResource(Res.string.memorials_empty_title),
            text = stringResource(Res.string.memorials_empty_text),
            modifier = Modifier.padding(start = 23.dp, top = 23.dp, end = 23.dp, bottom = 23.dp),
            art = { EmptyArt(sealColor = sealColor) },
        ) {
            AppPrimaryButton(
                text = stringResource(Res.string.memorials_add_deceased),
                onClick = { onIntent(MemorialsIntent.NavigateToDeceasedForm) },
                modifier = Modifier.fillMaxWidth(),
                icon = DesignRes.drawable.ic_plus,
            )
            if (hasEventButton) {
                AppTextButton(
                    text = stringResource(Res.string.memorials_add_event),
                    onClick = { onIntent(MemorialsIntent.NavigateToEventForm()) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun EmptyArt(sealColor: Color) {
    Box(modifier = Modifier.padding(start = 10.dp, bottom = 12.dp)) {
        AppPortraitFrame(size = 88.dp, photo = null)
        AppSeal(
            size = 44.dp,
            modifier = Modifier.offset(x = 54.dp, y = 92.dp),
        ) {
            Image(
                painter = painterResource(DesignRes.drawable.ic_plus),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(sealColor),
            )
        }
    }
}

@Composable
private fun LoadingSkeleton(
    color: Color,
    isShimmering: Boolean,
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    if (isVisible) {
        Column(
            modifier = Modifier.padding(top = 38.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(109.dp)
                        .shimmerLoading(backgroundColor = color, shape = RoundedCornerShape18dp, isEnable = isShimmering),
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(
    textColor: Color,
    onRetry: () -> Unit,
) {
    AppGlass(
        modifier = Modifier
            .padding(top = 26.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape18dp,
    ) {
        Column(
            modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(text = stringResource(Res.string.memorials_error), color = { textColor }, style = BodyMediumBold)
            AppTextButton(text = stringResource(Res.string.calendar_retry), onClick = onRetry)
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialsContentPreview() {
    Theme(isDark = false) { MemorialsContent(state = MemorialsPreviewData.listState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialsContentDarkPreview() {
    Theme(isDark = true) { MemorialsContent(state = MemorialsPreviewData.listState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialsEmptyPreview() {
    Theme(isDark = false) { MemorialsContent(state = MemorialsState(isLoading = false), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialsEventsOnlyPreview() {
    Theme(isDark = false) {
        MemorialsContent(state = MemorialsPreviewData.listState().copy(memorials = emptyList()), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialsAddSheetPreview() {
    Theme(isDark = false) {
        MemorialsContent(state = MemorialsPreviewData.listState().copy(showAddSheet = true), onIntent = {})
    }
}

@Preview(widthDp = 320, heightDp = 800)
@Composable
private fun MemorialsLongNamePreview() {
    Theme(isDark = false) {
        MemorialsContent(state = MemorialsPreviewData.listState(fullName = "Nguyễn Thị Hoàng Lan Phương Thảo Ngọc Bích"), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MemorialsLargeFontPreview() {
    Theme(isDark = false) { MemorialsContent(state = MemorialsPreviewData.listState(), onIntent = {}) }
}
