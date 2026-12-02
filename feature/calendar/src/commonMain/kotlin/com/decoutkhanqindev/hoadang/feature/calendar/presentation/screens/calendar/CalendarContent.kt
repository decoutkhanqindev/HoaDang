package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.painterResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_down
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_pick_month_year
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.components.lunarMonthsText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.components.MonthYearPickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMemorialCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGrid
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridCell
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridLegend
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number60
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayCellUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MoonMarkValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.StubSubtitleUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarMonthState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_anniversary
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_day_off
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_description
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_full_moon
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_marks
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_new_moon
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_occasion
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_cell_today
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_date_converter
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_error
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_holidays
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_kind_final
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_kind_first
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_kind_regular
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_lunar_date
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_date_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_description
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_final
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_first
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_regular
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_1
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_10
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_11
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_12
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_2
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_3
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_4
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_5
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_6
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_7
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_8
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_9
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_month_short
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_nearest_anniversary
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_nearest_days_left
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_nearest_kind
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_nearest_today
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_nearest_tomorrow
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_next_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_previous_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_father
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_maternal_grandfather
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_maternal_grandmother
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_mother
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_paternal_grandfather
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_paternal_grandmother
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_retry
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_stub_days_ago
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_stub_days_left
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_stub_solar_term
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_stub_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_stub_tomorrow
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_tab_memorials
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_tab_month
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_today
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_year
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_convert
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival

@Composable
fun CalendarContent(
    state: CalendarState,
    onIntent: (CalendarIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val month = state.month

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 238.dp,
                redY = 612.dp,
                redSize = 190.dp,
                blueX = (-130).dp,
                blueY = 300.dp,
                blueSize = 240.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 12.dp, top = 58.dp, end = 12.dp, bottom = 24.dp + bottomBarInset),
        ) {
            AppSegmentedTabs(
                options = listOf(
                    stringResource(Res.string.calendar_tab_month),
                    stringResource(Res.string.calendar_tab_memorials),
                ),
                selectedIndex = 0,
                onSelect = { index -> if (index == 1) onIntent(CalendarIntent.Open.NavigateToMemorials) },
            )
            Spacer(modifier = Modifier.height(6.dp))
            when {
                month.grid != null -> {
                    MonthBlock(grid = month.grid, onIntent = onIntent)
                    DayCards(month = month, onIntent = onIntent)
                }
                state.hasError -> ErrorCard(onRetry = { onIntent(CalendarIntent.Retry) })
            }
        }
        MonthYearPickerSheet(picker = state.picker, onIntent = onIntent)
        AppTopBar(
            title = stringResource(Res.string.calendar_title),
            isLarge = true,
            isScrolled = isScrolled,
        ) {
            AppTextButton(
                text = stringResource(Res.string.calendar_today),
                onClick = { onIntent(CalendarIntent.Month.SelectToday) },
            )
            AppIconButton(
                icon = DesignRes.drawable.ic_hd_festival,
                contentDescription = stringResource(Res.string.calendar_holidays),
                onClick = { onIntent(CalendarIntent.Open.NavigateToHolidays) },
            )
            AppIconButton(
                icon = DesignRes.drawable.ic_hd_convert,
                contentDescription = stringResource(Res.string.calendar_date_converter),
                onClick = { onIntent(CalendarIntent.Open.NavigateToDateConverter) },
            )
        }
    }
}

@Composable
private fun MonthBlock(
    grid: MonthGridUiModel,
    onIntent: (CalendarIntent) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(top = 14.dp, bottom = 12.dp)) {
            Row(
                modifier = Modifier.padding(start = 17.dp, end = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val pickLabel = stringResource(Res.string.calendar_pick_month_year)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .onClick(shape = RoundedCornerShape14dp) { onIntent(CalendarIntent.Picker.ShowMonthYearPicker) }
                        .semantics(mergeDescendants = true) {
                            contentDescription = pickLabel
                            role = Role.Button
                        },
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasicText(text = grid.month.toString(), color = { c.primaryDeep }, style = Number60)
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        BasicText(text = stringResource(monthName(grid.month)), color = { c.textPrimary }, style = TitleLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BasicText(
                                text = stringResource(Res.string.calendar_year, grid.year),
                                color = { c.textMuted },
                                style = BodySmallSemiBold,
                            )
                            Image(
                                painter = painterResource(DesignRes.drawable.ic_caret_down),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .size(16.dp),
                                colorFilter = ColorFilter.tint(c.textMuted),
                            )
                        }
                    }
                }
                AppIconButton(
                    icon = DesignRes.drawable.ic_caret_left,
                    contentDescription = stringResource(Res.string.calendar_previous_month),
                    onClick = { onIntent(CalendarIntent.Month.ShowPreviousMonth) },
                    iconSize = 22.dp,
                    isEnabled = grid.canGoPrevious,
                )
                AppIconButton(
                    icon = DesignRes.drawable.ic_caret_right,
                    contentDescription = stringResource(Res.string.calendar_next_month),
                    onClick = { onIntent(CalendarIntent.Month.ShowNextMonth) },
                    iconSize = 22.dp,
                    isEnabled = grid.canGoNext,
                )
            }
            BasicText(
                text = lunarMonthsText(grid.lunarMonths),
                color = { c.textMuted },
                style = LabelLarge,
                modifier = Modifier.padding(start = 17.dp, top = 2.dp, end = 17.dp),
            )
            SwipeableGrid(grid = grid, onIntent = onIntent)
            AppMonthGridLegend(modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun SwipeableGrid(
    grid: MonthGridUiModel,
    onIntent: (CalendarIntent) -> Unit,
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val isAnimated = LocalMotionLevel.current != MotionLevel.MINIMAL
    val cells = grid.cells.map { it.toAppMonthGridCell() }

    AppMonthGrid(
        cells = cells,
        selectedIndex = grid.selectedIndex,
        onSelect = { index -> grid.cells.getOrNull(index)?.let { onIntent(CalendarIntent.Month.SelectDay(it.date)) } },
        modifier = Modifier
            .padding(top = 4.dp)
            .graphicsLayer { translationX = offsetX.value }
            .pointerInput(grid.canGoPrevious, grid.canGoNext, isAnimated) {
                val edge = 12.dp.toPx()
                var isTracking = false
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        isTracking = start.x > edge && start.x < size.width - edge
                        total = 0f
                    },
                    onDragEnd = {
                        if (isTracking) {
                            val step = when {
                                total < -size.width * 0.3f && grid.canGoNext -> 1
                                total > size.width * 0.3f && grid.canGoPrevious -> -1
                                else -> 0
                            }
                            if (step != 0) {
                                onIntent(if (step > 0) CalendarIntent.Month.ShowNextMonth else CalendarIntent.Month.ShowPreviousMonth)
                            }
                            scope.launch {
                                if (step != 0) offsetX.snapTo(if (isAnimated) step * size.width * 0.3f else 0f)
                                offsetX.animateTo(0f, tween(if (isAnimated) AppMotion.DurationMillis.Base else 0, easing = AppMotion.Easing.Enter))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { offsetX.animateTo(0f) } },
                    onHorizontalDrag = { change, dragAmount ->
                        if (isTracking) {
                            change.consume()
                            total += dragAmount
                            scope.launch { offsetX.snapTo(total) }
                        }
                    },
                )
            },
    )
}

@Composable
private fun DayCards(
    month: CalendarMonthState,
    onIntent: (CalendarIntent) -> Unit,
) {
    Column(
        modifier = Modifier.padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        month.selectedDay?.let { stub ->
            AppDateStub(
                weekday = stub.weekdayName.uppercase(),
                day = stub.day.toString(),
                month = stringResource(Res.string.calendar_month_short, stub.month),
                title = stringResource(Res.string.calendar_stub_title, stub.lunarDateText, stub.dayCanChi),
                subtitle = stubSubtitle(stub),
                onClick = { onIntent(CalendarIntent.Open.NavigateToDayDetail) },
            )
        }
        month.dayItems.forEach { item ->
            key(item.key) {
                when (item) {
                    is DayItemUiModel.Memorial -> MemorialCard(card = item.card, onIntent = onIntent)
                    is DayItemUiModel.Event -> month.selectedDay?.let { stub ->
                        AppDateStub(
                            weekday = stub.weekdayName.uppercase(),
                            day = stub.day.toString(),
                            month = stringResource(Res.string.calendar_month_short, stub.month),
                            title = item.card.title,
                            subtitle = stringResource(Res.string.calendar_lunar_date, item.card.lunarDateText),
                            onClick = { onIntent(CalendarIntent.Open.NavigateToEventForm(item.card.eventId)) },
                        )
                    }
                    is DayItemUiModel.Occasion -> month.selectedDay?.let { stub ->
                        AppDateStub(
                            weekday = stub.weekdayName.uppercase(),
                            day = stub.day.toString(),
                            month = stringResource(Res.string.calendar_month_short, stub.month),
                            title = item.title,
                            subtitle = stringResource(Res.string.calendar_lunar_date, item.lunarDateText),
                            onClick = { onIntent(CalendarIntent.Open.NavigateToFestival(item.occasionId)) },
                        )
                    }
                }
            }
        }
        month.nearestItem?.takeIf { month.dayItems.isEmpty() }?.let { NearestStub(item = it, onIntent = onIntent) }
    }
}

@Composable
private fun MemorialCard(
    card: MemorialCardUiModel,
    onIntent: (CalendarIntent) -> Unit,
) {
    val relation = relationLabel(card.relation, card.customRelation, card.fullName)
    AppMemorialCard(
        relationLabel = relation,
        fullName = card.fullName,
        dateLine = stringResource(Res.string.calendar_memorial_date_line, card.lunarDayMonth, card.weekdayName, card.dayMonth),
        kindLine = when (card.kind) {
            AnniversaryKindValue.FIRST -> stringResource(Res.string.calendar_memorial_first)
            AnniversaryKindValue.FINAL -> stringResource(Res.string.calendar_memorial_final)
            AnniversaryKindValue.REGULAR -> stringResource(Res.string.calendar_memorial_regular, card.yearNumber)
        },
        daysLeft = card.daysLeft.coerceAtLeast(0),
        photo = card.photo,
        contentDescription = stringResource(Res.string.calendar_memorial_description, relation),
        onClick = { onIntent(CalendarIntent.Open.NavigateToMemorial(card.deceasedId)) },
    )
}

@Composable
private fun NearestStub(
    item: UpcomingStubUiModel,
    onIntent: (CalendarIntent) -> Unit,
) {
    val isAnniversary = item.kind == UpcomingStubKindValue.ANNIVERSARY
    val name = if (isAnniversary) {
        val relation = item.relation?.let { relationLabel(it, item.customRelation, item.title) } ?: item.title
        stringResource(
            Res.string.calendar_nearest_anniversary,
            if (item.relation == RelationValue.OTHER || item.relation == null) relation else relation.lowercase(),
        )
    } else {
        item.title
    }
    AppDateStub(
        weekday = item.weekdayName.uppercase(),
        day = item.day.toString(),
        month = stringResource(Res.string.calendar_month_short, item.month),
        title = when (item.daysLeft) {
            0 -> stringResource(Res.string.calendar_nearest_today, name)
            1 -> stringResource(Res.string.calendar_nearest_tomorrow, name)
            else -> stringResource(Res.string.calendar_nearest_days_left, name, item.daysLeft)
        },
        subtitle = when (item.anniversaryKind) {
            null -> stringResource(Res.string.calendar_lunar_date, item.lunarDateText)
            else -> stringResource(Res.string.calendar_nearest_kind, item.lunarDateText, stringResource(kindName(item.anniversaryKind)))
        },
        onClick = {
            onIntent(
                if (isAnniversary) {
                    CalendarIntent.Open.NavigateToMemorial(item.targetId)
                } else {
                    CalendarIntent.Open.NavigateToEventForm(item.targetId)
                },
            )
        },
        tone = AppGlassTint.RED,
    )
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape18dp,
    ) {
        Column(
            modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(text = stringResource(Res.string.calendar_error), color = { c.textPrimary }, style = BodyMediumBold)
            AppTextButton(text = stringResource(Res.string.calendar_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun stubSubtitle(stub: DayStubUiModel): String = when (val subtitle = stub.subtitle) {
    is StubSubtitleUiModel.Tomorrow -> stringResource(Res.string.calendar_stub_tomorrow, subtitle.text)
    is StubSubtitleUiModel.SolarTerm -> stringResource(Res.string.calendar_stub_solar_term, subtitle.name)
    is StubSubtitleUiModel.DaysFromToday -> if (subtitle.days > 0) {
        stringResource(Res.string.calendar_stub_days_left, subtitle.days, subtitle.solarTermName)
    } else {
        stringResource(Res.string.calendar_stub_days_ago, -subtitle.days, subtitle.solarTermName)
    }
}

@Composable
private fun relationLabel(relation: RelationValue, customRelation: String?, fallback: String): String = when (relation) {
    RelationValue.PATERNAL_GRANDFATHER -> stringResource(Res.string.calendar_relation_paternal_grandfather)
    RelationValue.PATERNAL_GRANDMOTHER -> stringResource(Res.string.calendar_relation_paternal_grandmother)
    RelationValue.MATERNAL_GRANDFATHER -> stringResource(Res.string.calendar_relation_maternal_grandfather)
    RelationValue.MATERNAL_GRANDMOTHER -> stringResource(Res.string.calendar_relation_maternal_grandmother)
    RelationValue.FATHER -> stringResource(Res.string.calendar_relation_father)
    RelationValue.MOTHER -> stringResource(Res.string.calendar_relation_mother)
    RelationValue.OTHER -> customRelation?.takeIf { it.isNotBlank() } ?: fallback
}

@Composable
private fun DayCellUiModel.toAppMonthGridCell(): AppMonthGridCell {
    val marks = listOfNotNull(
        Res.string.calendar_cell_full_moon.takeIf { moonMark == MoonMarkValue.FULL_MOON },
        Res.string.calendar_cell_new_moon.takeIf { moonMark == MoonMarkValue.NEW_MOON },
        Res.string.calendar_cell_occasion.takeIf { hasOccasion },
        Res.string.calendar_cell_anniversary.takeIf { hasAnniversary },
        Res.string.calendar_cell_day_off.takeIf { isDayOff },
    ).map { stringResource(it) }
    val base = stringResource(Res.string.calendar_cell_description, weekdayName, dayMonthName, lunarDateText)
    val withMarks = if (marks.isEmpty()) base else stringResource(Res.string.calendar_cell_marks, base, marks.joinToString(", "))
    return AppMonthGridCell(
        primary = solarDay,
        secondary = lunarLabel,
        isSecondaryAccent = moonMark != MoonMarkValue.NONE,
        isInMonth = isInMonth,
        isSunday = isSunday,
        isFullMoon = moonMark == MoonMarkValue.FULL_MOON,
        isNewMoon = moonMark == MoonMarkValue.NEW_MOON,
        hasOccasion = hasOccasion,
        hasAnniversary = hasAnniversary,
        isDayOff = isDayOff,
        contentDescription = if (isToday) stringResource(Res.string.calendar_cell_today, withMarks) else withMarks,
    )
}

private fun monthName(month: Int): StringResource = when (month) {
    1 -> Res.string.calendar_month_1
    2 -> Res.string.calendar_month_2
    3 -> Res.string.calendar_month_3
    4 -> Res.string.calendar_month_4
    5 -> Res.string.calendar_month_5
    6 -> Res.string.calendar_month_6
    7 -> Res.string.calendar_month_7
    8 -> Res.string.calendar_month_8
    9 -> Res.string.calendar_month_9
    10 -> Res.string.calendar_month_10
    11 -> Res.string.calendar_month_11
    else -> Res.string.calendar_month_12
}

private fun kindName(kind: AnniversaryKindValue): StringResource = when (kind) {
    AnniversaryKindValue.FIRST -> Res.string.calendar_kind_first
    AnniversaryKindValue.FINAL -> Res.string.calendar_kind_final
    AnniversaryKindValue.REGULAR -> Res.string.calendar_kind_regular
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun CalendarContentPreview() {
    Theme(isDark = false) {
        CalendarContent(state = CalendarPreviewData.monthState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun CalendarContentDarkPreview() {
    Theme(isDark = true) {
        CalendarContent(state = CalendarPreviewData.monthState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun CalendarMemorialDayPreview() {
    Theme(isDark = false) {
        CalendarContent(state = CalendarPreviewData.memorialDayState(), onIntent = {})
    }
}

@Preview(widthDp = 320, heightDp = 900)
@Composable
private fun CalendarLongNamePreview() {
    Theme(isDark = false) {
        CalendarContent(state = CalendarPreviewData.memorialDayState(fullName = "Nguyễn Thị Hoàng Lan Phương Thảo Ngọc Bích"), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun CalendarSixWeeksPreview() {
    Theme(isDark = false) {
        CalendarContent(state = CalendarPreviewData.monthState(year = 2026, month = 8), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun CalendarLargeFontPreview() {
    Theme(isDark = false) {
        CalendarContent(state = CalendarPreviewData.monthState(), onIntent = {})
    }
}
