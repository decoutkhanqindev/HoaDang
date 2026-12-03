package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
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
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLunarDateSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRejectHapticEffect
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReminderSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSelectField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_blank
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_repeat
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_trash
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.columns
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.dateOf
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.errorText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.leapNote
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.resultLine
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.rowText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.summary
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.timeLabel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventDateState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFieldsState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_cancel
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_confirm
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_text
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_date_not_existing
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_too_long
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_reminder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_basis
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_date
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_date_placeholder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_date_solar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_delete
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_delete_text
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_delete_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_error_date
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_error_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_lunar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_name
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_picker_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_reminder_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_save_add
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_solar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_this_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_title_add
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_title_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_yearly
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_yearly_note
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun EventFormContent(
    state: EventFormState,
    onIntent: (EventFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val fields = state.fields
    val date = state.date

    AppRejectHapticEffect(hasError = fields.titleError != null || date.dateError != null)

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 470.dp,
                redSize = 190.dp,
                blueX = (-110).dp,
                blueY = 200.dp,
                blueSize = 190.dp,
            ),
        )
        if (!state.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appBlurSource(zIndex = 1f)
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .imePadding()
                    .padding(start = 16.dp, top = 68.dp, end = 16.dp, bottom = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AppTextField(
                    label = stringResource(Res.string.event_form_name),
                    value = fields.title,
                    onValueChange = { onIntent(EventFormIntent.Field.ChangeTitle(it)) },
                    error = when (fields.titleError) {
                        FieldErrorValue.REQUIRED -> stringResource(Res.string.event_form_error_title)
                        null -> null
                        else -> stringResource(Res.string.deceased_form_error_too_long)
                    },
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText(
                        text = stringResource(Res.string.event_form_basis),
                        modifier = Modifier.padding(start = 2.dp),
                        color = { c.textMuted },
                        style = LabelLargeSemiBold,
                    )
                    AppSegmentedTabs(
                        options = listOf(stringResource(Res.string.event_form_lunar), stringResource(Res.string.event_form_solar)),
                        selectedIndex = if (date.isLunar) 0 else 1,
                        onSelect = { onIntent(EventFormIntent.Date.SelectCalendarType(isLunar = it == 0)) },
                    )
                }
                DateField(date = date, fields = fields, onIntent = onIntent)
                AppGlass(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape20dp,
                ) {
                    AppSwitchRow(
                        title = stringResource(Res.string.event_form_yearly),
                        isChecked = fields.isYearly,
                        onCheckedChange = { onIntent(EventFormIntent.Field.ToggleYearly(it)) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                        subtitle = stringResource(Res.string.event_form_yearly_note),
                        icon = DesignRes.drawable.ic_repeat,
                        hasDivider = false,
                    )
                }
                AppSelectField(
                    label = stringResource(Res.string.deceased_form_reminder),
                    value = state.reminder.rowText(),
                    onClick = { onIntent(EventFormIntent.Reminder.ShowReminderSheet) },
                    leadingIcon = DesignRes.drawable.ic_bell_ringing,
                    trailingIcon = DesignRes.drawable.ic_caret_right,
                )
                AppPrimaryButton(
                    text = stringResource(if (state.isEditing) Res.string.deceased_form_save_edit else Res.string.event_form_save_add),
                    onClick = { onIntent(EventFormIntent.Form.ConfirmSave) },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth(),
                    isLoading = state.isSaving,
                )
            }
        }
        AppTopBar(
            title = stringResource(if (state.isEditing) Res.string.event_form_title_edit else Res.string.event_form_title_add),
            onNavigateBack = { onIntent(EventFormIntent.Form.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            if (state.isEditing) {
                AppIconButton(
                    icon = DesignRes.drawable.ic_trash,
                    contentDescription = stringResource(Res.string.event_form_delete),
                    onClick = { onIntent(EventFormIntent.Form.ShowDeleteConfirm) },
                )
            }
            AppTextButton(
                text = stringResource(Res.string.deceased_form_save),
                onClick = { onIntent(EventFormIntent.Form.ConfirmSave) },
                isEnabled = !state.isSaving && !state.isLoading,
            )
        }
        DatePickerSheet(date = date, onIntent = onIntent)
        AppReminderSheet(
            isVisible = state.reminderSheet.isVisible,
            title = stringResource(Res.string.event_form_reminder_title),
            daysBefore = state.reminderSheet.daysBefore,
            onDaysChange = { onIntent(EventFormIntent.Reminder.ChangeReminderDays(it)) },
            minuteOfDay = state.reminderSheet.minuteOfDay,
            timeLabel = state.reminderSheet.timeLabel(),
            onMinuteOfDayChange = { onIntent(EventFormIntent.Reminder.ChangeReminderTime(it)) },
            summary = state.reminderSheet.summary(),
            onConfirm = { onIntent(EventFormIntent.Reminder.ConfirmReminder) },
            onDismiss = { onIntent(EventFormIntent.Reminder.DismissReminderSheet) },
        )
        AppConfirmSheet(
            isVisible = state.showDiscardConfirm,
            title = stringResource(Res.string.deceased_form_discard_title),
            description = stringResource(Res.string.deceased_form_discard_text),
            confirmLabel = stringResource(Res.string.deceased_form_discard_confirm),
            onConfirm = { onIntent(EventFormIntent.Form.ConfirmDiscard) },
            onDismiss = { onIntent(EventFormIntent.Form.DismissDiscard) },
            cancelLabel = stringResource(Res.string.deceased_form_discard_cancel),
        )
        AppConfirmSheet(
            isVisible = state.showDeleteConfirm,
            title = stringResource(Res.string.event_form_delete_title, fields.title),
            description = stringResource(Res.string.event_form_delete_text),
            confirmLabel = stringResource(Res.string.event_form_delete),
            onConfirm = { onIntent(EventFormIntent.Form.ConfirmDelete) },
            onDismiss = { onIntent(EventFormIntent.Form.DismissDeleteConfirm) },
        )
    }
}

@Composable
private fun DateField(
    date: EventDateState,
    fields: EventFieldsState,
    onIntent: (EventFormIntent) -> Unit,
) {
    AppSelectField(
        label = stringResource(Res.string.event_form_date),
        value = date.dateText.takeIf { date.hasDate },
        onClick = { onIntent(EventFormIntent.Date.ShowDatePicker) },
        placeholder = stringResource(Res.string.event_form_date_placeholder),
        hint = when {
            date.nextText == null -> null
            fields.isYearly -> stringResource(Res.string.event_form_this_year, date.nextText)
            date.isLunar -> stringResource(Res.string.event_form_date_solar, date.nextText)
            else -> null
        },
        error = when (date.dateError) {
            FieldErrorValue.REQUIRED -> stringResource(Res.string.event_form_error_date)
            null -> null
            else -> stringResource(Res.string.deceased_form_error_date_not_existing)
        },
        trailingIcon = DesignRes.drawable.ic_calendar_blank,
    )
}

@Composable
private fun DatePickerSheet(
    date: EventDateState,
    onIntent: (EventFormIntent) -> Unit,
) {
    val picker = date.picker
    val isLunar = picker.mode == DatePickerModeValue.LUNAR
    AppLunarDateSheet(
        isVisible = picker.isVisible,
        title = stringResource(Res.string.event_form_picker_title),
        columns = picker.columns(),
        onSelect = { column, index ->
            val (day, month, year) = picker.dateOf(column, index)
            onIntent(EventFormIntent.Date.ChangePickerDate(day, month, year))
        },
        resultText = picker.resultLine(),
        errorText = picker.errorText(),
        onConfirm = { onIntent(EventFormIntent.Date.ConfirmDate) },
        onDismiss = { onIntent(EventFormIntent.Date.DismissDatePicker) },
        isLeapMonth = picker.isLeapMonth.takeIf { isLunar },
        leapNote = if (isLunar) picker.leapNote() else "",
        isLeapEnabled = picker.canToggleLeapMonth,
        onLeapMonthChange = { onIntent(EventFormIntent.Date.ToggleLeapMonth(it)) },
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun EventFormEmptyPreview() {
    Theme(isDark = false) { EventFormContent(state = EventFormState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun EventFormFilledPreview() {
    Theme(isDark = false) { EventFormContent(state = EventFormPreviewData.filled(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun EventFormDarkPreview() {
    Theme(isDark = true) { EventFormContent(state = EventFormPreviewData.filled(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun EventFormLargeFontPreview() {
    Theme(isDark = false) { EventFormContent(state = EventFormPreviewData.filled(), onIntent = {}) }
}
