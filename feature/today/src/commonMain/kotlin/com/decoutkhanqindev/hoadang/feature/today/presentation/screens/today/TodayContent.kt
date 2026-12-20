package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number60
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.chiName
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDayLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppShareCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppShareSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTieTag
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bodhi
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.datepicker.DatePickerSheet
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.QuoteUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.dayLeafSharedKey
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.components.TearableDayLeaf
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayDayState
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayReminderState
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayState
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayUpcomingState
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_chip_today
import com.decoutkhanqindev.hoadang.feature.today.resources.today_create_event
import com.decoutkhanqindev.hoadang.feature.today.resources.today_day_detail
import com.decoutkhanqindev.hoadang.feature.today.resources.today_day_items
import com.decoutkhanqindev.hoadang.feature.today.resources.today_error
import com.decoutkhanqindev.hoadang.feature.today.resources.today_leaf_description
import com.decoutkhanqindev.hoadang.feature.today.resources.today_lunar_year
import com.decoutkhanqindev.hoadang.feature.today.resources.today_next_day
import com.decoutkhanqindev.hoadang.feature.today.resources.today_practice
import com.decoutkhanqindev.hoadang.feature.today.resources.today_practice_instrument
import com.decoutkhanqindev.hoadang.feature.today.resources.today_practice_meditation
import com.decoutkhanqindev.hoadang.feature.today.resources.today_practice_sutras
import com.decoutkhanqindev.hoadang.feature.today.resources.today_previous_day
import com.decoutkhanqindev.hoadang.feature.today.resources.today_quote
import com.decoutkhanqindev.hoadang.feature.today.resources.today_quote_mark
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminder_card_body
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminder_card_enable
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminder_card_hide
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminder_card_title
import com.decoutkhanqindev.hoadang.feature.today.resources.today_retry
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_lunar
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_ram
import com.decoutkhanqindev.hoadang.feature.today.resources.today_settings
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_day
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_quote
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_quote_date
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_quote_title
import com.decoutkhanqindev.hoadang.feature.today.resources.today_title
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_anniversary
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_days_ago
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_days_left
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_lunar
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_month
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_moon_today
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_moon_tomorrow
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_prayer_mung1
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_prayer_ram
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_today
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_tomorrow
import com.decoutkhanqindev.hoadang.feature.today.resources.today_upcoming_with_reminder
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.appSharedBounds

@Composable
fun TodayContent(
    state: TodayState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    shareLayer: GraphicsLayer = rememberGraphicsLayer(),
    toastState: AppToastState = rememberAppToastState(),
) {
    val c = LocalAppColors.current
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val day = state.day

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
        ) {
            DayLeafSection(state = state, onIntent = onIntent)
            if (day.isOtherDay) {
                DayItemsSection(day = day, onIntent = onIntent)
            } else {
                if (state.isPracticeFirst) {
                    PracticeSection(onIntent = onIntent)
                    UpcomingSection(upcoming = state.upcoming, reminder = state.reminder, onIntent = onIntent)
                } else {
                    UpcomingSection(upcoming = state.upcoming, reminder = state.reminder, onIntent = onIntent)
                    PracticeSection(onIntent = onIntent)
                }
                state.quote?.let { QuoteSection(quote = it, onIntent = onIntent) }
            }
        }

        TodayTopBar(
            title = if (day.isOtherDay) day.leaf?.dayMonth.orEmpty() else stringResource(Res.string.today_title),
            isOtherDay = day.isOtherDay,
            isScrolled = isScrolled,
            onIntent = onIntent,
        )

        DatePickerSheet(
            isVisible = state.picker.showDatePicker,
            picker = state.picker.picker,
            onModeChange = { onIntent(TodayIntent.Picker.ChangePickerMode(it)) },
            onSelectDate = { onIntent(TodayIntent.Picker.SelectPickerDate(it)) },
            onChangeMonth = { onIntent(TodayIntent.Picker.ChangePickerMonth(it)) },
            onSelectToday = { onIntent(TodayIntent.Picker.SelectPickerToday) },
            onConfirm = { onIntent(TodayIntent.Picker.ConfirmPickerDate) },
            onDismiss = { onIntent(TodayIntent.Picker.DismissDatePicker) },
        )
        ShareSheets(state = state, shareLayer = shareLayer, onIntent = onIntent)
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomBarInset),
        )
    }
}

@Composable
private fun ShareSheets(
    state: TodayState,
    shareLayer: GraphicsLayer,
    onIntent: (TodayIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val share = state.share
    val leaf = state.day.leaf
    val quote = state.quote

    AppShareSheet(
        isVisible = share.showShareDay && leaf != null,
        title = stringResource(Res.string.today_share_day),
        onShare = { onIntent(TodayIntent.Share.ShareImage) },
        onSave = { onIntent(TodayIntent.Share.SaveImage) },
        onDismiss = { onIntent(TodayIntent.Share.DismissShareDay) },
        isBusy = share.isPreparingImage,
    ) {
        if (leaf != null) {
            AppShareCard(exportLayer = shareLayer) { DayLeaf(leaf = leaf) }
        }
    }
    AppShareSheet(
        isVisible = share.showShareQuote && quote != null && leaf != null,
        title = stringResource(Res.string.today_share_quote_title),
        onShare = { onIntent(TodayIntent.Share.ShareImage) },
        onSave = { onIntent(TodayIntent.Share.SaveImage) },
        onDismiss = { onIntent(TodayIntent.Share.DismissShareQuote) },
        isBusy = share.isPreparingImage,
    ) {
        if (quote != null && leaf != null) {
            AppShareCard(
                exportLayer = shareLayer,
                contentWidth = 300.dp,
                footer = {
                    BasicText(
                        text = stringResource(Res.string.today_share_quote_date, leaf.shareDate, leaf.lunarText),
                        color = { c.primaryDeep },
                        style = LabelLargeSemiBold,
                    )
                },
            ) {
                QuoteCard(quote = quote)
            }
        }
    }
}

@Composable
private fun TodayTopBar(
    title: String,
    isOtherDay: Boolean,
    isScrolled: Boolean,
    onIntent: (TodayIntent) -> Unit,
) {
    val fadeMillis = if (LocalMotionLevel.current == MotionLevel.MINIMAL) 0 else 150

    AppTopBar(
        title = title,
        isLarge = true,
        isScrolled = isScrolled,
    ) {
        AnimatedVisibility(
            visible = isOtherDay,
            enter = fadeIn(tween(fadeMillis)),
            exit = fadeOut(tween(fadeMillis)),
        ) {
            AppChip(
                text = stringResource(Res.string.today_chip_today),
                isSelected = false,
                onClick = { onIntent(TodayIntent.Day.SelectToday) },
            )
        }
        AppIconButton(
            icon = DesignRes.drawable.ic_share_network,
            contentDescription = stringResource(Res.string.today_share_day),
            onClick = { onIntent(TodayIntent.Share.ShowShareDay) },
        )
        AppIconButton(
            icon = DesignRes.drawable.ic_gear_six,
            contentDescription = stringResource(Res.string.today_settings),
            onClick = { onIntent(TodayIntent.Upcoming.NavigateToSettings) },
        )
    }
}

@Composable
private fun DayLeafSection(
    state: TodayState,
    onIntent: (TodayIntent) -> Unit,
) {
    val leaf = state.day.leaf
    when {
        state.hasError -> ErrorCard(onRetry = { onIntent(TodayIntent.Day.ReloadDay) })
        leaf != null -> TearableDayLeaf(
            leaf = leaf,
            onSwipePrevious = { onIntent(TodayIntent.Day.SelectPreviousDay) },
            onSwipeNext = { onIntent(TodayIntent.Day.SelectNextDay) },
            modifier = Modifier.appSharedBounds(key = dayLeafSharedKey(leaf.date), shape = RoundedCornerShape18dp),
            canTear = !state.day.isLeafFading,
        ) { shownLeaf, leafModifier ->
            DayLeaf(leaf = shownLeaf, modifier = leafModifier, onIntent = onIntent)
        }

        else -> LoadingSkeleton()
    }
}

@Composable
private fun DayLeaf(
    leaf: DayLeafUiModel,
    modifier: Modifier = Modifier,
    onIntent: ((TodayIntent) -> Unit)? = null,
) {
    val muted = LocalAppColors.current.textMuted
    val hourLabels = remember { Chi.entries.map(::chiName) }

    AppDayLeaf(
        weekday = leaf.weekday,
        monthYear = leaf.monthYear,
        solarDay = leaf.solarDay,
        sealLabel = stringResource(leaf.sealLabel),
        lunarDay = leaf.lunarDay,
        lunarMonth = leaf.lunarMonth,
        lunarYear = stringResource(Res.string.today_lunar_year, leaf.lunarYear),
        dayCanChi = leaf.dayCanChi,
        monthCanChi = leaf.monthCanChi,
        solarTerm = leaf.solarTerm,
        hourLabels = hourLabels,
        goodHourIndexes = leaf.goodHourIndexes,
        currentHourIndex = leaf.currentHourIndex,
        contentDescription = stringResource(
            Res.string.today_leaf_description,
            leaf.weekday,
            leaf.dayMonth,
            leaf.date.year,
            leaf.lunarFull,
            leaf.dayCanChi,
            leaf.monthCanChi,
            leaf.solarTerm,
        ),
        modifier = modifier,
        onSolarDayClick = onIntent?.let { { it(TodayIntent.Picker.ShowDatePicker) } },
        actions = onIntent?.let { send ->
            {
                AppTextButton(
                    text = stringResource(Res.string.today_previous_day),
                    onClick = { send(TodayIntent.Day.SelectPreviousDay) },
                    color = muted,
                    leadingIcon = DesignRes.drawable.ic_caret_left,
                )
                AppTextButton(
                    text = stringResource(Res.string.today_day_detail),
                    onClick = { send(TodayIntent.Day.NavigateToDayDetail) },
                )
                AppTextButton(
                    text = stringResource(Res.string.today_next_day),
                    onClick = { send(TodayIntent.Day.SelectNextDay) },
                    color = muted,
                    trailingIcon = DesignRes.drawable.ic_caret_right,
                )
            }
        },
    )
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    if (isVisible) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(402.dp)
                    .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape18dp, isEnable = isShimmering),
            )
            repeat(2) {
                Box(
                    modifier = Modifier
                        .padding(top = if (it == 0) 48.dp else 0.dp)
                        .fillMaxWidth()
                        .height(88.dp)
                        .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape16dp, isEnable = isShimmering),
                )
            }
        }
    }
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
            BasicText(text = stringResource(Res.string.today_error), color = { c.textPrimary }, style = BodyMediumBold)
            AppTextButton(text = stringResource(Res.string.today_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalAppColors.current

    BasicText(
        text = text,
        modifier = Modifier
            .padding(top = 20.dp, bottom = 10.dp)
            .semantics { heading() },
        color = { c.textPrimary },
        style = TitleLarge.withHalo(),
    )
}

@Composable
private fun UpcomingSection(
    upcoming: TodayUpcomingState,
    reminder: TodayReminderState,
    onIntent: (TodayIntent) -> Unit,
) {
    Collapsible(isVisible = upcoming.items.isNotEmpty() || reminder.showReminderCard) {
        SectionTitle(text = stringResource(Res.string.today_upcoming))
    }
    Collapsible(isVisible = reminder.showReminderCard) {
        ReminderCard(onIntent = onIntent)
    }
    UpcomingStubs(items = upcoming.items, onIntent = onIntent)
}

@Composable
private fun Collapsible(
    isVisible: Boolean,
    content: @Composable () -> Unit,
) {
    val durationMillis = when (LocalMotionLevel.current) {
        MotionLevel.FULL -> AppMotion.DurationMillis.Base
        MotionLevel.REDUCED -> AppMotion.DurationMillis.Quick
        MotionLevel.MINIMAL -> 0
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(durationMillis, easing = AppMotion.Easing.Enter)) +
            expandVertically(tween(durationMillis, easing = AppMotion.Easing.Enter)),
        exit = fadeOut(tween(durationMillis, easing = AppMotion.Easing.Exit)) +
            shrinkVertically(tween(durationMillis, easing = AppMotion.Easing.Exit)),
    ) {
        content()
    }
}

@Composable
private fun ReminderCard(onIntent: (TodayIntent) -> Unit) {
    val c = LocalAppColors.current
    val bell = painterResource(DesignRes.drawable.ic_bell_ringing)

    AppGlass(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape20dp,
        tint = AppGlassTint.RED,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(
                    modifier = Modifier
                        .size(26.dp)
                        .drawIcon(bell) { c.accentRed },
                )
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = stringResource(Res.string.today_reminder_card_title),
                        color = { c.textPrimary },
                        style = BodyLargeBold,
                    )
                    BasicText(
                        text = stringResource(Res.string.today_reminder_card_body),
                        color = { c.textMuted },
                        style = BodySmall,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTextButton(
                    text = stringResource(Res.string.today_reminder_card_hide),
                    onClick = { onIntent(TodayIntent.Reminder.DismissReminderCard) },
                    color = c.textMuted,
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.today_reminder_card_enable),
                    onClick = { onIntent(TodayIntent.Reminder.ConfirmEnableReminders) },
                    modifier = Modifier.widthIn(min = 132.dp),
                    height = 44.dp,
                )
            }
        }
    }
}

@Composable
private fun DayItemsSection(
    day: TodayDayState,
    onIntent: (TodayIntent) -> Unit,
) {
    SectionTitle(text = stringResource(Res.string.today_day_items))
    UpcomingStubs(items = day.dayItems, onIntent = onIntent)
    AppSecondaryButton(
        text = stringResource(Res.string.today_create_event),
        onClick = { onIntent(TodayIntent.Upcoming.NavigateToEventForm) },
        modifier = Modifier
            .padding(top = if (day.dayItems.isEmpty()) 0.dp else 8.dp)
            .fillMaxWidth(),
        icon = DesignRes.drawable.ic_calendar_plus,
        height = 50.dp,
    )
}

@Composable
private fun UpcomingStubs(
    items: List<UpcomingUiModel>,
    onIntent: (TodayIntent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            key(item.key) {
                AppDateStub(
                    weekday = item.weekday.uppercase(),
                    day = item.day.toString(),
                    month = stringResource(Res.string.today_upcoming_month, item.month),
                    title = upcomingTitle(item),
                    subtitle = upcomingSubtitle(item),
                    onClick = { onIntent(TodayIntent.Upcoming.OpenUpcomingItem(item)) },
                    tone = if (item.kind.isRed) AppGlassTint.RED else AppGlassTint.PRIMARY,
                )
            }
        }
    }
}

@Composable
private fun upcomingTitle(item: UpcomingUiModel): String {
    if (item.kind.isMoonDay && item.daysLeft == 0) return stringResource(Res.string.today_upcoming_moon_today, item.name)
    if (item.kind.isMoonDay && item.daysLeft == 1) return stringResource(Res.string.today_upcoming_moon_tomorrow, item.name)
    val name = if (item.kind == UpcomingKindValue.ANNIVERSARY) {
        stringResource(Res.string.today_upcoming_anniversary, item.name)
    } else {
        item.name.replaceFirstChar { it.uppercase() }
    }
    return when {
        item.daysLeft == 0 -> stringResource(Res.string.today_upcoming_today, name)
        item.daysLeft == 1 -> stringResource(Res.string.today_upcoming_tomorrow, name)
        item.daysLeft < 0 -> stringResource(Res.string.today_upcoming_days_ago, name, -item.daysLeft)
        else -> stringResource(Res.string.today_upcoming_days_left, name, item.daysLeft)
    }
}

@Composable
private fun upcomingSubtitle(item: UpcomingUiModel): String {
    val base = when (item.kind) {
        UpcomingKindValue.MUNG1 -> stringResource(Res.string.today_upcoming_prayer_mung1)
        UpcomingKindValue.RAM -> stringResource(Res.string.today_upcoming_prayer_ram)
        else -> stringResource(Res.string.today_upcoming_lunar, item.lunarText)
    }
    val reminderTime = item.reminderTime ?: return base
    return stringResource(Res.string.today_upcoming_with_reminder, base, reminderTime)
}

@Composable
private fun PracticeSection(onIntent: (TodayIntent) -> Unit) {
    SectionTitle(text = stringResource(Res.string.today_practice))
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppTieTag(
            icon = DesignRes.drawable.hd_mo,
            text = stringResource(Res.string.today_practice_instrument),
            onClick = { onIntent(TodayIntent.Upcoming.NavigateToInstrument) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        AppTieTag(
            icon = DesignRes.drawable.hd_sutra,
            text = stringResource(Res.string.today_practice_sutras),
            onClick = { onIntent(TodayIntent.Upcoming.NavigateToSutras) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        AppTieTag(
            icon = DesignRes.drawable.hd_bodhi,
            text = stringResource(Res.string.today_practice_meditation),
            onClick = { onIntent(TodayIntent.Upcoming.NavigateToMeditationSetup) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun QuoteSection(
    quote: QuoteUiModel,
    onIntent: (TodayIntent) -> Unit,
) {
    SectionTitle(text = stringResource(Res.string.today_quote))
    QuoteCard(quote = quote) {
        AppIconButton(
            icon = DesignRes.drawable.ic_share_network,
            contentDescription = stringResource(Res.string.today_share_quote),
            onClick = { onIntent(TodayIntent.Share.ShowShareQuote) },
            modifier = Modifier.align(Alignment.BottomEnd),
            iconSize = 22.dp,
        )
    }
}

@Composable
private fun QuoteCard(
    quote: QuoteUiModel,
    modifier: Modifier = Modifier,
    action: @Composable BoxScope.() -> Unit = {},
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
        ) {
            BasicText(
                text = stringResource(Res.string.today_quote_mark),
                modifier = Modifier
                    .height(with(LocalDensity.current) { 34.sp.toDp() })
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .lineBox(Number60.lineHeight),
                color = { c.accentRed },
                style = Number60,
            )
            BasicText(text = quote.text, color = { c.textPrimary }, style = ReadingMedium)
            BasicText(
                text = quote.source,
                modifier = Modifier.padding(top = 8.dp),
                color = { c.textMuted },
                style = BodySmallSemiBold,
            )
        }
        action()
    }
}

private fun previewLeaf(date: LocalDate, isToday: Boolean, hasHours: Boolean = true): DayLeafUiModel = DayLeafUiModel(
    date = date,
    weekday = if (date.day == 8) "Thứ Ba" else "Thứ Tư",
    monthYear = "Tháng 12 · 2026",
    dayMonth = "${date.day} tháng 12",
    shareDate = "Thứ Ba, ${date.day}/12/2026",
    lunarShort = "30/10",
    lunarText = "30 tháng 10",
    solarDay = date.day.toString(),
    sealLabel = if (date.day == 23) Res.string.today_seal_ram else Res.string.today_seal_lunar,
    lunarDay = if (date.day == 23) "15" else "30",
    lunarMonth = if (date.day == 23) "tháng 11" else "tháng 10",
    lunarYear = "Bính Ngọ",
    lunarFull = "30 tháng 10 năm Bính Ngọ",
    dayCanChi = if (date.day == 23) "Tân Mùi" else "Bính Thìn",
    monthCanChi = if (date.day == 23) "Canh Tý" else "Kỷ Hợi",
    solarTerm = if (date.day == 23) "Đông chí" else "Đại tuyết",
    goodHourIndexes = if (hasHours) setOf(2, 4, 5, 8, 9, 11) else null,
    currentHourIndex = if (isToday) 3 else null,
)

private fun previewUpcoming(): List<UpcomingUiModel> = listOf(
    UpcomingUiModel(
        kind = UpcomingKindValue.MUNG1,
        date = LocalDate(2026, 12, 9),
        targetId = "p_mung1",
        weekday = "Thứ Tư",
        day = 9,
        month = 12,
        name = "mùng 1 tháng 11",
        lunarText = "",
        daysLeft = 1,
        reminderTime = "18:00",
    ),
    UpcomingUiModel(
        kind = UpcomingKindValue.ANNIVERSARY,
        date = LocalDate(2026, 12, 16),
        targetId = "1",
        weekday = "Thứ Tư",
        day = 16,
        month = 12,
        name = "bà nội",
        lunarText = "8 tháng 11",
        daysLeft = 8,
        reminderTime = null,
    ),
)

private fun previewState(
    isOtherDay: Boolean = false,
    isPracticeFirst: Boolean = false,
    hasHours: Boolean = true,
    showReminderCard: Boolean = false,
): TodayState {
    val today = LocalDate(2026, 12, 8)
    val selected = if (isOtherDay) LocalDate(2026, 12, 23) else today
    return TodayState(
        isLoading = false,
        quote = QuoteUiModel(text = "Công cha như núi Thái Sơn,\nNghĩa mẹ như nước trong nguồn chảy ra.", source = "Ca dao"),
        isPracticeFirst = isPracticeFirst,
        day = TodayDayState(
            today = today,
            selectedDate = selected,
            leaf = previewLeaf(selected, isToday = !isOtherDay, hasHours = hasHours),
            dayItems = if (isOtherDay) {
                listOf(
                    UpcomingUiModel(
                        kind = UpcomingKindValue.RAM,
                        date = selected,
                        targetId = "p_ram",
                        weekday = "Thứ Tư",
                        day = 23,
                        month = 12,
                        name = "rằm tháng 11",
                        lunarText = "",
                        daysLeft = 15,
                        reminderTime = null,
                    ),
                )
            } else {
                emptyList()
            },
        ),
        upcoming = TodayUpcomingState(items = previewUpcoming()),
        reminder = TodayReminderState(showReminderCard = showReminderCard),
    )
}

@Preview(widthDp = 360, heightDp = 1100)
@Composable
private fun TodayContentPreview() {
    Theme { TodayContent(state = previewState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1600, fontScale = 2f)
@Composable
private fun TodayContentLargeFontPreview() {
    Theme { TodayContent(state = previewState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun TodayContentOtherDayPreview() {
    Theme { TodayContent(state = previewState(isOtherDay = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1100)
@Composable
private fun TodayContentPracticeFirstNoHoursPreview() {
    Theme { TodayContent(state = previewState(isPracticeFirst = true, hasHours = false), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1100)
@Composable
private fun TodayContentNoReminderPreview() {
    Theme { TodayContent(state = previewState(showReminderCard = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1800, fontScale = 2f)
@Composable
private fun TodayContentNoReminderLargeFontPreview() {
    Theme { TodayContent(state = previewState(showReminderCard = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun TodayContentErrorPreview() {
    Theme { TodayContent(state = TodayState(isLoading = false, hasError = true), onIntent = {}) }
}
