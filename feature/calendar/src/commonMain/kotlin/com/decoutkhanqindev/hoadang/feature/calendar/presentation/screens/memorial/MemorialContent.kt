package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBadge
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppCheckRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPortraitFrame
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReminderSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pencil_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_trash
import com.decoutkhanqindev.hoadang.core.designsystem.resources.memorial_days_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.memorial_today
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number44
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.anniversaryKindLine
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.relationLabel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.MemorialHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.eveningDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.remindDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_death_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_death_line_no_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_delete
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_delete_text
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_delete_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_next_lunar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_note
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_offerings
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_photo_description
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_prayer_final
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_prayer_first
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_prayer_regular
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_evening_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_line
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_sheet_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_summary
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_summary_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_afternoon
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_morning
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_this_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_title
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MemorialContent(
    state: MemorialState,
    onIntent: (MemorialIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val header = state.page.header
    val relation = header?.let { relationLabel(it.relation, it.customRelation, it.fullName) }.orEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 470.dp,
                redSize = 200.dp,
                blueX = (-110).dp,
                blueY = 150.dp,
                blueSize = 200.dp,
            ),
        )
        if (header != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appBlurSource(zIndex = 1f)
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                HeaderBlock(header = header, relation = relation)
                ThisYearBlock(
                    header = header,
                    onReminderClick = { onIntent(MemorialIntent.Reminder.ShowReminderSheet) },
                    modifier = Modifier.padding(top = 14.dp),
                )
                if (state.page.prayerId != null) {
                    AppPrimaryButton(
                        text = stringResource(prayerLabel(header.kind)),
                        onClick = { onIntent(MemorialIntent.Page.NavigateToPrayer) },
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                        icon = DesignRes.drawable.ic_hd_scroll,
                    )
                }
                if (state.page.offerings.isNotEmpty()) {
                    OfferingsBlock(
                        offerings = state.page.offerings,
                        onToggle = { onIntent(MemorialIntent.Page.ToggleOffering(it)) },
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
                state.page.note?.let { note ->
                    NoteBlock(note = note, modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
        AppTopBar(
            title = stringResource(Res.string.memorial_title),
            onNavigateBack = { onIntent(MemorialIntent.Page.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            if (header != null) {
                AppIconButton(
                    icon = DesignRes.drawable.ic_pencil_simple,
                    contentDescription = stringResource(Res.string.memorial_edit),
                    onClick = { onIntent(MemorialIntent.Page.NavigateToEdit) },
                )
                AppIconButton(
                    icon = DesignRes.drawable.ic_trash,
                    contentDescription = stringResource(Res.string.memorial_delete),
                    onClick = { onIntent(MemorialIntent.Delete.ShowDeleteConfirm) },
                )
            }
        }
        AppConfirmSheet(
            isVisible = state.delete.showDeleteConfirm,
            title = stringResource(Res.string.memorial_delete_title, relation),
            description = stringResource(Res.string.memorial_delete_text),
            confirmLabel = stringResource(Res.string.memorial_delete),
            onConfirm = { onIntent(MemorialIntent.Delete.ConfirmDelete) },
            onDismiss = { onIntent(MemorialIntent.Delete.DismissDeleteConfirm) },
        )
        ReminderSheet(
            sheet = state.reminder,
            eveningTime = header?.eveningTime.orEmpty(),
            onIntent = onIntent,
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun HeaderBlock(
    header: MemorialHeaderUiModel,
    relation: String,
) {
    val c = LocalAppColors.current
    val deathLine = header.deathSolarYear
        ?.let { stringResource(Res.string.memorial_death_line, header.deathLunarFull, it) }
        ?: stringResource(Res.string.memorial_death_line_no_year, header.deathLunarFull)

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppPortraitFrame(
            size = 98.dp,
            photo = header.photo,
            contentDescription = stringResource(Res.string.memorial_photo_description, relation),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp),
        ) {
            BasicText(text = relation, color = { c.textPrimary }, style = DisplayMedium)
            BasicText(text = header.fullName, color = { c.textBody }, style = BodyLargeSemiBold)
            BasicText(text = deathLine, color = { c.textMuted }, style = BodySmall)
            AppBadge(
                text = anniversaryKindLine(header.kind, header.yearNumber),
                modifier = Modifier.padding(top = 8.dp),
                tint = AppGlassTint.RED,
            )
        }
    }
}

@Composable
private fun ThisYearBlock(
    header: MemorialHeaderUiModel,
    onReminderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(start = 17.dp, top = 17.dp, end = 17.dp, bottom = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .bottomDivider(),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp, bottom = 14.dp),
                ) {
                    BasicText(text = stringResource(Res.string.memorial_this_year), color = { c.textMuted }, style = LabelMediumSemiBold)
                    BasicText(
                        text = stringResource(Res.string.memorial_next_lunar, header.nextLunarText),
                        modifier = Modifier.padding(top = 2.dp),
                        color = { c.textPrimary },
                        style = HeadlineLarge,
                    )
                    BasicText(text = header.nextDateText, color = { c.textBody }, style = BodyLargeSemiBold)
                }
                CountSeal(daysLeft = header.daysLeft.coerceAtLeast(0))
            }
            ReminderRow(header = header, onClick = onReminderClick)
        }
    }
}

@Composable
private fun CountSeal(daysLeft: Int) {
    val c = LocalAppColors.current
    val isNear = daysLeft <= 30
    val color = if (isNear) c.accentRedDeep else c.primaryDeep
    val description = daysLeft(daysLeft)

    AppSeal(
        size = 88.dp,
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        tint = if (isNear) AppGlassTint.RED else AppGlassTint.PRIMARY,
    ) {
        if (daysLeft == 0) {
            BasicText(text = stringResource(DesignRes.string.memorial_today), color = { color }, maxLines = 1, style = LabelLargeBold)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(text = daysLeft.toString(), color = { color }, maxLines = 1, style = Number44)
                BasicText(text = stringResource(DesignRes.string.memorial_days_left), color = { color }, maxLines = 1, style = LabelMediumBold)
            }
        }
    }
}

@Composable
private fun ReminderRow(
    header: MemorialHeaderUiModel,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .onClick(action = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(DesignRes.drawable.ic_bell_ringing),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(c.primaryMain),
        )
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = stringResource(Res.string.memorial_reminder_line, header.reminderDays, header.reminderTime),
                color = { c.textPrimary },
                style = BodyMediumSemiBold,
            )
            if (header.isEveningEnabled) {
                BasicText(
                    text = stringResource(Res.string.memorial_reminder_evening_line, header.eveningTime),
                    color = { c.textMuted },
                    style = BodySmall,
                )
            }
        }
        Image(
            painter = painterResource(DesignRes.drawable.ic_caret_right),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            colorFilter = ColorFilter.tint(c.textMuted),
        )
    }
}

@Composable
private fun OfferingsBlock(
    offerings: List<OfferingItemUiModel>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(start = 17.dp, top = 14.dp, end = 17.dp, bottom = 6.dp)) {
            BasicText(text = stringResource(Res.string.memorial_offerings), color = { c.textPrimary }, style = TitleLarge)
            offerings.forEachIndexed { position, item ->
                AppCheckRow(
                    text = item.text,
                    isChecked = item.isChecked,
                    onCheckedChange = { onToggle(item.index) },
                    hasDivider = position < offerings.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun NoteBlock(
    note: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(text = stringResource(Res.string.memorial_note), color = { c.textPrimary }, style = TitleLarge)
            BasicText(text = note, color = { c.textBody }, style = BodyLarge)
        }
    }
}

@Composable
private fun ReminderSheet(
    sheet: ReminderSheetUiModel,
    eveningTime: String,
    onIntent: (MemorialIntent) -> Unit,
) {
    val time = timeShort(LocalTime(sheet.minuteOfDay / 60, sheet.minuteOfDay % 60))
    val remindDate = sheet.remindDate
    val eveningDate = sheet.eveningDate
    val evening = eveningDate.takeIf { sheet.isEveningEnabled == true }
    val summary = when {
        remindDate != null && evening != null -> stringResource(
            Res.string.memorial_reminder_summary_evening,
            time,
            weekdayName(remindDate),
            dayMonth(remindDate),
            eveningTime,
            weekdayName(evening),
            dayMonth(evening),
        )
        remindDate != null -> stringResource(Res.string.memorial_reminder_summary, time, weekdayName(remindDate), dayMonth(remindDate))
        evening != null -> stringResource(Res.string.memorial_reminder_summary, eveningTime, weekdayName(evening), dayMonth(evening))
        else -> null
    }

    AppReminderSheet(
        isVisible = sheet.isVisible,
        title = stringResource(Res.string.memorial_reminder_title),
        daysBefore = sheet.daysBefore,
        onDaysChange = { onIntent(MemorialIntent.Reminder.ChangeReminderDays(it)) },
        minuteOfDay = sheet.minuteOfDay,
        timeLabel = stringResource(timePeriod(sheet.minuteOfDay / 60), time),
        onMinuteOfDayChange = { onIntent(MemorialIntent.Reminder.ChangeReminderTime(it)) },
        summary = summary,
        onConfirm = { onIntent(MemorialIntent.Reminder.ConfirmReminder) },
        onDismiss = { onIntent(MemorialIntent.Reminder.DismissReminderSheet) },
        isEveningEnabled = sheet.isEveningEnabled,
        eveningLine = eveningDate
            ?.let { stringResource(Res.string.memorial_reminder_sheet_evening, eveningTime, weekdayName(it), dayMonth(it)) }
            .orEmpty(),
        onEveningChange = { onIntent(MemorialIntent.Reminder.ToggleEveningReminder(it)) },
    )
}

private fun timePeriod(hour: Int) = when (hour) {
    in 0..11 -> Res.string.memorial_reminder_time_morning
    in 12..17 -> Res.string.memorial_reminder_time_afternoon
    else -> Res.string.memorial_reminder_time_evening
}

private fun prayerLabel(kind: AnniversaryKindValue) = when (kind) {
    AnniversaryKindValue.FIRST -> Res.string.memorial_prayer_first
    AnniversaryKindValue.FINAL -> Res.string.memorial_prayer_final
    AnniversaryKindValue.REGULAR -> Res.string.memorial_prayer_regular
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialContentPreview() {
    Theme(isDark = false) { MemorialContent(state = MemorialPreviewData.pageState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialContentDarkPreview() {
    Theme(isDark = true) { MemorialContent(state = MemorialPreviewData.pageState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialTodayPreview() {
    Theme(isDark = false) { MemorialContent(state = MemorialPreviewData.pageState(daysLeft = 0), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialNoOfferingsPreview() {
    Theme(isDark = false) {
        val state = MemorialPreviewData.pageState(daysLeft = 71)
        MemorialContent(
            state = state.copy(page = state.page.copy(prayerId = null, offerings = emptyList(), note = "Ông thích hoa cúc vàng.")),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialDeleteConfirmPreview() {
    Theme(isDark = false) {
        MemorialContent(
            state = MemorialPreviewData.pageState().copy(delete = MemorialPreviewData.pageState().delete.copy(showDeleteConfirm = true)),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MemorialReminderSheetPreview() {
    Theme(isDark = false) { MemorialContent(state = MemorialPreviewData.pageState().copy(reminder = MemorialPreviewData.reminderSheet), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MemorialLargeFontPreview() {
    Theme(isDark = false) { MemorialContent(state = MemorialPreviewData.pageState(), onIntent = {}) }
}
