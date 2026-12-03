package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLunarDateSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRejectHapticEffect
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReminderSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSelectField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextArea
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_blank
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_convert
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.labelRes
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.columns
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.dateOf
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.errorText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.leapNote
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.resultLine
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.AnniversaryPreviewUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.eveningLine
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.rowText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.summary
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.timeLabel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_final
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_memorial_first
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_custom_relation
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_death_date
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_death_date_solar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_death_placeholder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_death_solar
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_death_value
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_cancel
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_confirm
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_text
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_discard_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_custom_relation
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_date_not_existing
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_death_date
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_death_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_full_name
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_relation
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_error_too_long
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_full_name
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_kind_regular
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_note
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_note_count
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_note_placeholder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_relation
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_relation_other
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_reminder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save_add
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_solar_only
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_this_year
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_title_add
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_title_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun DeceasedFormContent(
    state: DeceasedFormState,
    onIntent: (DeceasedFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val fields = state.fields
    val nameRequester = remember { BringIntoViewRequester() }
    val relationRequester = remember { BringIntoViewRequester() }
    val dateRequester = remember { BringIntoViewRequester() }
    val hasError = fields.fullNameError != null || fields.relationError != null ||
        fields.customRelationError != null || state.date.dateError != null

    LaunchedEffect(state.errorRevision) {
        if (state.errorRevision == 0) return@LaunchedEffect
        when {
            fields.fullNameError != null -> nameRequester.bringIntoView()
            fields.relationError != null || fields.customRelationError != null -> relationRequester.bringIntoView()
            state.date.dateError != null -> dateRequester.bringIntoView()
        }
    }
    AppRejectHapticEffect(hasError = hasError)

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 520.dp,
                redSize = 190.dp,
                blueX = (-110).dp,
                blueY = 220.dp,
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
                    .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AppTextField(
                    label = stringResource(Res.string.deceased_form_full_name),
                    value = fields.fullName,
                    onValueChange = { onIntent(DeceasedFormIntent.Field.ChangeFullName(it)) },
                    modifier = Modifier.bringIntoViewRequester(nameRequester),
                    error = fields.fullNameError?.let { fieldErrorText(it, Res.string.deceased_form_error_full_name) },
                )
                RelationBlock(
                    relation = fields.relation,
                    customRelation = fields.customRelation,
                    relationError = fields.relationError,
                    customRelationError = fields.customRelationError,
                    onIntent = onIntent,
                    modifier = Modifier.bringIntoViewRequester(relationRequester),
                )
                DeathDateBlock(state = state, onIntent = onIntent, modifier = Modifier.bringIntoViewRequester(dateRequester))
                state.date.thisYear?.let { ThisYearCard(preview = it) }
                AppSelectField(
                    label = stringResource(Res.string.deceased_form_reminder),
                    value = state.reminder.rowText(),
                    onClick = { onIntent(DeceasedFormIntent.Reminder.ShowReminderSheet) },
                    leadingIcon = DesignRes.drawable.ic_bell_ringing,
                    trailingIcon = DesignRes.drawable.ic_caret_right,
                )
                AppTextArea(
                    label = stringResource(Res.string.deceased_form_note),
                    value = fields.note,
                    onValueChange = { onIntent(DeceasedFormIntent.Field.ChangeNote(it)) },
                    placeholder = stringResource(Res.string.deceased_form_note_placeholder),
                    hint = if (fields.note.length >= DeceasedFormViewModel.NOTE_COUNTER_FROM) {
                        stringResource(Res.string.deceased_form_note_count, fields.note.length, DeceasedFormViewModel.NOTE_MAX)
                    } else {
                        null
                    },
                    minHeight = 92.dp,
                )
                AppPrimaryButton(
                    text = stringResource(if (state.isEditing) Res.string.deceased_form_save_edit else Res.string.deceased_form_save_add),
                    onClick = { onIntent(DeceasedFormIntent.Form.ConfirmSave) },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth(),
                    isLoading = state.isSaving,
                )
            }
        }
        AppTopBar(
            title = stringResource(if (state.isEditing) Res.string.deceased_form_title_edit else Res.string.deceased_form_title_add),
            onNavigateBack = { onIntent(DeceasedFormIntent.Form.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            AppTextButton(
                text = stringResource(Res.string.deceased_form_save),
                onClick = { onIntent(DeceasedFormIntent.Form.ConfirmSave) },
                isEnabled = !state.isSaving && !state.isLoading,
            )
        }
        DatePickerSheet(picker = state.date.picker, onIntent = onIntent)
        ReminderSheet(sheet = state.reminderSheet, onIntent = onIntent)
        AppConfirmSheet(
            isVisible = state.showDiscardConfirm,
            title = stringResource(Res.string.deceased_form_discard_title),
            description = stringResource(Res.string.deceased_form_discard_text),
            confirmLabel = stringResource(Res.string.deceased_form_discard_confirm),
            onConfirm = { onIntent(DeceasedFormIntent.Form.ConfirmDiscard) },
            onDismiss = { onIntent(DeceasedFormIntent.Form.DismissDiscard) },
            cancelLabel = stringResource(Res.string.deceased_form_discard_cancel),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelationBlock(
    relation: RelationValue?,
    customRelation: String,
    relationError: FieldErrorValue?,
    customRelationError: FieldErrorValue?,
    onIntent: (DeceasedFormIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.deceased_form_relation),
            modifier = Modifier.padding(start = 2.dp),
            color = { c.textMuted },
            style = LabelLargeSemiBold,
        )
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RelationValue.entries.forEach { value ->
                AppChip(
                    text = value.labelRes()?.let { stringResource(it) } ?: stringResource(Res.string.deceased_form_relation_other),
                    isSelected = value == relation,
                    onClick = { onIntent(DeceasedFormIntent.Field.SelectRelation(value)) },
                )
            }
        }
        if (relationError != null) {
            BasicText(
                text = stringResource(Res.string.deceased_form_error_relation),
                modifier = Modifier.padding(start = 2.dp),
                color = { c.statusDanger },
                style = BodySmall,
            )
        }
        if (relation == RelationValue.OTHER) {
            AppTextField(
                label = stringResource(Res.string.deceased_form_custom_relation),
                value = customRelation,
                onValueChange = { onIntent(DeceasedFormIntent.Field.ChangeCustomRelation(it)) },
                error = customRelationError?.let { fieldErrorText(it, Res.string.deceased_form_error_custom_relation) },
            )
        }
    }
}

@Composable
private fun DeathDateBlock(
    state: DeceasedFormState,
    onIntent: (DeceasedFormIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = state.date
    val deathDate = date.deathDate

    Column(modifier = modifier) {
        AppSelectField(
            label = stringResource(Res.string.deceased_form_death_date),
            value = date.deathLunarFull?.let { full -> deathDate?.let { stringResource(Res.string.deceased_form_death_value, full, it.year) } },
            onClick = { onIntent(DeceasedFormIntent.Date.ShowLunarDatePicker) },
            placeholder = stringResource(Res.string.deceased_form_death_placeholder),
            hint = date.deathSolarText?.let { stringResource(Res.string.deceased_form_death_solar, it) },
            error = date.dateError?.let { fieldErrorText(it, Res.string.deceased_form_error_death_date) },
            trailingIcon = DesignRes.drawable.ic_calendar_blank,
        )
        AppTextButton(
            text = stringResource(Res.string.deceased_form_solar_only),
            onClick = { onIntent(DeceasedFormIntent.Date.ShowSolarDatePicker) },
            leadingIcon = DesignRes.drawable.ic_hd_convert,
        )
    }
}

@Composable
private fun ThisYearCard(preview: AnniversaryPreviewUiModel) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape16dp,
        tint = AppGlassTint.PRIMARY,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(DesignRes.drawable.ic_calendar_check),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(c.primaryMain),
            )
            Column {
                BasicText(
                    text = stringResource(Res.string.deceased_form_this_year, preview.nextDateText),
                    color = { c.textPrimary },
                    style = BodyMediumBold,
                )
                BasicText(
                    text = when (preview.kind) {
                        AnniversaryKindValue.FIRST -> stringResource(Res.string.calendar_memorial_first)
                        AnniversaryKindValue.FINAL -> stringResource(Res.string.calendar_memorial_final)
                        AnniversaryKindValue.REGULAR -> stringResource(Res.string.deceased_form_kind_regular, preview.yearNumber)
                    },
                    color = { c.textMuted },
                    style = BodySmall,
                )
            }
        }
    }
}

@Composable
private fun DatePickerSheet(
    picker: DatePickerUiModel,
    onIntent: (DeceasedFormIntent) -> Unit,
) {
    val isLunar = picker.mode == DatePickerModeValue.LUNAR
    AppLunarDateSheet(
        isVisible = picker.isVisible,
        title = stringResource(if (isLunar) Res.string.deceased_form_death_date else Res.string.deceased_form_death_date_solar),
        columns = picker.columns(),
        onSelect = { column, index ->
            val (day, month, year) = picker.dateOf(column, index)
            onIntent(DeceasedFormIntent.Date.ChangePickerDate(day, month, year))
        },
        resultText = picker.resultLine(),
        errorText = picker.errorText(),
        onConfirm = { onIntent(DeceasedFormIntent.Date.ConfirmDate) },
        onDismiss = { onIntent(DeceasedFormIntent.Date.DismissDatePicker) },
        isLeapMonth = picker.isLeapMonth.takeIf { isLunar },
        leapNote = if (isLunar) picker.leapNote() else "",
        isLeapEnabled = picker.canToggleLeapMonth,
        onLeapMonthChange = { onIntent(DeceasedFormIntent.Date.ToggleLeapMonth(it)) },
    )
}

@Composable
private fun ReminderSheet(
    sheet: ReminderSheetUiModel,
    onIntent: (DeceasedFormIntent) -> Unit,
) {
    AppReminderSheet(
        isVisible = sheet.isVisible,
        title = stringResource(Res.string.memorial_reminder_title),
        daysBefore = sheet.daysBefore,
        onDaysChange = { onIntent(DeceasedFormIntent.Reminder.ChangeReminderDays(it)) },
        minuteOfDay = sheet.minuteOfDay,
        timeLabel = sheet.timeLabel(),
        onMinuteOfDayChange = { onIntent(DeceasedFormIntent.Reminder.ChangeReminderTime(it)) },
        summary = sheet.summary(),
        onConfirm = { onIntent(DeceasedFormIntent.Reminder.ConfirmReminder) },
        onDismiss = { onIntent(DeceasedFormIntent.Reminder.DismissReminderSheet) },
        isEveningEnabled = sheet.isEveningEnabled,
        eveningLine = sheet.eveningLine(),
        onEveningChange = { onIntent(DeceasedFormIntent.Reminder.ToggleEveningReminder(it)) },
    )
}

@Composable
private fun fieldErrorText(error: FieldErrorValue, required: StringResource): String = when (error) {
    FieldErrorValue.REQUIRED -> stringResource(required)
    FieldErrorValue.TOO_LONG -> stringResource(Res.string.deceased_form_error_too_long)
    FieldErrorValue.YEAR_OUT_OF_RANGE -> stringResource(Res.string.deceased_form_error_death_year)
    FieldErrorValue.DATE_NOT_EXISTING -> stringResource(Res.string.deceased_form_error_date_not_existing)
}

@Preview(widthDp = 360, heightDp = 1000)
@Composable
private fun DeceasedFormEmptyPreview() {
    Theme(isDark = false) { DeceasedFormContent(state = DeceasedFormState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1000)
@Composable
private fun DeceasedFormFilledPreview() {
    Theme(isDark = false) { DeceasedFormContent(state = DeceasedFormPreviewData.filled(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1000)
@Composable
private fun DeceasedFormDarkPreview() {
    Theme(isDark = true) { DeceasedFormContent(state = DeceasedFormPreviewData.filled(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1000)
@Composable
private fun DeceasedFormErrorsPreview() {
    Theme(isDark = false) { DeceasedFormContent(state = DeceasedFormPreviewData.errors(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun DeceasedFormDatePickerPreview() {
    Theme(isDark = false) { DeceasedFormContent(state = DeceasedFormPreviewData.picker(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1000, fontScale = 2f)
@Composable
private fun DeceasedFormLargeFontPreview() {
    Theme(isDark = false) { DeceasedFormContent(state = DeceasedFormPreviewData.filled(), onIntent = {}) }
}
