package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedError
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedSaveResult
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.PreviewAnniversaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toRelation
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toRelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.datePickerOf
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.resolve
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.withDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.DeceasedFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.toAnniversaryPreviewUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toAnniversaryReminder
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedPhotoState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class DeceasedFormViewModel(
    private val args: DeceasedFormArgs,
    private val getDeceasedUseCase: GetDeceasedUseCase,
    private val saveDeceasedUseCase: SaveDeceasedUseCase,
    private val previewAnniversaryUseCase: PreviewAnniversaryUseCase,
    private val convertLunarToSolarUseCase: ConvertLunarToSolarUseCase,
    private val convertSolarToLunarUseCase: ConvertSolarToLunarUseCase,
    private val portraitManager: PortraitManager,
    private val analytics: Analytics,
    clock: Clock,
    timeZone: () -> TimeZone,
) : BaseViewModel<DeceasedFormState, DeceasedFormIntent, DeceasedFormEffect>(
    DeceasedFormState(isLoading = args.deceasedId != null, isEditing = args.deceasedId != null),
) {
    private val today: LocalDate = clock.now().toLocalDateTime(timeZone()).date
    private val todayLunarYear: Int = LunarCalendar.dayOf(today).lunar.year
    private var loaded: Deceased? = null
    private var pickerJob: Job? = null
    private var previewJob: Job? = null
    private var removedTmpPath: String? = null
    private var photoFileJob: Job? = null

    init {
        val deceasedId = args.deceasedId
        val prefill = args.prefill
        when {
            deceasedId != null -> load(deceasedId)
            prefill != null -> showDeathDate(prefill)
        }
    }

    override fun onIntent(intent: DeceasedFormIntent) = when (intent) {
        is DeceasedFormIntent.Field -> onFieldIntent(intent)
        is DeceasedFormIntent.Date -> onDateIntent(intent)
        is DeceasedFormIntent.Reminder -> onReminderIntent(intent)
        is DeceasedFormIntent.Photo -> onPhotoIntent(intent)
        is DeceasedFormIntent.Form -> onFormIntent(intent)
    }

    private fun onFieldIntent(intent: DeceasedFormIntent.Field) = when (intent) {
        is DeceasedFormIntent.Field.ChangeFullName -> updateState {
            copy(hasChanges = true, fields = fields.copy(fullName = intent.text.take(FULL_NAME_MAX), fullNameError = null))
        }
        is DeceasedFormIntent.Field.SelectRelation -> updateState {
            val customError = fields.customRelationError.takeIf { intent.relation == RelationValue.OTHER }
            copy(hasChanges = true, fields = fields.copy(relation = intent.relation, relationError = null, customRelationError = customError))
        }
        is DeceasedFormIntent.Field.ChangeCustomRelation -> updateState {
            copy(hasChanges = true, fields = fields.copy(customRelation = intent.text.take(CUSTOM_RELATION_MAX), customRelationError = null))
        }
        is DeceasedFormIntent.Field.ChangeNote -> updateState {
            copy(hasChanges = true, fields = fields.copy(note = intent.text.take(NOTE_MAX)))
        }
    }

    private fun onDateIntent(intent: DeceasedFormIntent.Date) = when (intent) {
        DeceasedFormIntent.Date.ShowLunarDatePicker -> showLunarPicker()
        DeceasedFormIntent.Date.ShowSolarDatePicker -> showSolarPicker()
        DeceasedFormIntent.Date.DismissDatePicker -> {
            pickerJob?.cancel()
            updateState { copy(date = date.copy(picker = date.picker.copy(isVisible = false))) }
        }
        is DeceasedFormIntent.Date.ChangePickerDate -> changePickerDate(intent.day, intent.month, intent.year)
        is DeceasedFormIntent.Date.ToggleLeapMonth -> toggleLeapMonth(intent.isEnabled)
        DeceasedFormIntent.Date.ConfirmDate -> confirmDate()
    }

    private fun onReminderIntent(intent: DeceasedFormIntent.Reminder) = when (intent) {
        DeceasedFormIntent.Reminder.ShowReminderSheet -> updateState {
            copy(reminderSheet = reminder.copy(isVisible = true, nextDate = date.thisYear?.nextDate, today = today))
        }
        DeceasedFormIntent.Reminder.DismissReminderSheet -> updateState { copy(reminderSheet = reminderSheet.copy(isVisible = false)) }
        is DeceasedFormIntent.Reminder.ChangeReminderDays -> updateState {
            copy(reminderSheet = reminderSheet.copy(daysBefore = intent.days.coerceIn(MIN_DAYS_BEFORE, MAX_DAYS_BEFORE)))
        }
        is DeceasedFormIntent.Reminder.ChangeReminderTime -> updateState {
            copy(reminderSheet = reminderSheet.copy(minuteOfDay = intent.minuteOfDay))
        }
        is DeceasedFormIntent.Reminder.ToggleEveningReminder -> updateState {
            copy(reminderSheet = reminderSheet.copy(isEveningEnabled = intent.isEnabled))
        }
        DeceasedFormIntent.Reminder.ConfirmReminder -> updateState {
            copy(hasChanges = true, reminder = reminderSheet.copy(isVisible = false), reminderSheet = reminderSheet.copy(isVisible = false))
        }
    }

    private fun onPhotoIntent(intent: DeceasedFormIntent.Photo) = when (intent) {
        DeceasedFormIntent.Photo.PickPhoto -> pickPhoto()
        is DeceasedFormIntent.Photo.PhotoPickerResult -> {
            updateState { copy(photo = photo.copy(isPicking = false)) }
            intent.sourcePath?.let { sendEffect(DeceasedFormEffect.Photo.NavigateToPortraitCrop(it)) } ?: Unit
        }
        is DeceasedFormIntent.Photo.PortraitCropResult -> useCroppedPhoto(intent.tmpPath)
        DeceasedFormIntent.Photo.ShowPortraitSheet -> updateState { copy(photo = photo.copy(showPortraitSheet = true)) }
        DeceasedFormIntent.Photo.DismissPortraitSheet -> updateState { copy(photo = photo.copy(showPortraitSheet = false)) }
        DeceasedFormIntent.Photo.NavigateToPortraitCrop -> {
            updateState { copy(photo = photo.copy(showPortraitSheet = false)) }
            state.value.photo.currentPath?.let { sendEffect(DeceasedFormEffect.Photo.NavigateToPortraitCrop(it)) } ?: Unit
        }
        DeceasedFormIntent.Photo.RemovePhoto -> removePhoto()
        is DeceasedFormIntent.Photo.UndoRemovePhotoResult -> undoRemovePhotoResult(intent.isUndone)
    }

    private fun onFormIntent(intent: DeceasedFormIntent.Form) = when (intent) {
        DeceasedFormIntent.Form.ConfirmSave -> confirmSave()
        DeceasedFormIntent.Form.NavigateBack -> navigateBack()
        DeceasedFormIntent.Form.ConfirmDiscard -> confirmDiscard()
        DeceasedFormIntent.Form.DismissDiscard -> updateState { copy(showDiscardConfirm = false) }
    }

    private fun load(deceasedId: Long) {
        viewModelScope.launch {
            getDeceasedUseCase(deceasedId)
                .onSuccess { deceased ->
                    if (deceased == null) {
                        sendEffect(DeceasedFormEffect.Form.NavigateBack(DeceasedFormEffect.Form.Message.ITEM_MISSING))
                        return@onSuccess
                    }
                    loaded = deceased
                    updateState {
                        copy(
                            isLoading = false,
                            fields = fields.copy(
                                fullName = deceased.fullName,
                                relation = deceased.relation.toRelationValue(),
                                customRelation = deceased.customRelation.orEmpty(),
                                note = deceased.note.orEmpty(),
                            ),
                            reminder = deceased.reminder.toReminderSheetUiModel(nextDate = null, today = today),
                            photo = photo.copy(photoPath = deceased.photoPath),
                        )
                    }
                    showDeathDate(deceased.deathDate)
                    deceased.photoPath?.let(::loadPhoto)
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read deceased $deceasedId failed" }
                    updateState { copy(isLoading = false) }
                }
        }
    }

    private fun showDeathDate(deathDate: LunarDate) {
        val solar = LunarCalendar.toSolar(deathDate)
        updateState {
            copy(
                date = date.copy(
                    deathDate = deathDate,
                    deathLunarFull = lunarFull(deathDate, LunarCalendar.yearCanChi(deathDate.year)),
                    deathSolarText = solar?.let { "${weekdayName(it)} ${solarDate(it)}" },
                    thisYear = null,
                    dateError = null,
                ),
            )
        }
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            previewAnniversaryUseCase(deathDate, today)
                .onSuccess { preview ->
                    val thisYear = preview?.toAnniversaryPreviewUiModel()
                    updateState { copy(date = date.copy(thisYear = thisYear), reminder = reminder.copy(nextDate = thisYear?.nextDate)) }
                }
                .onFailure { e -> log(tag).w(e) { "Preview anniversary of $deathDate failed" } }
        }
    }

    private fun showLunarPicker() {
        val current = state.value.date.deathDate
        val picker = datePickerOf(
            mode = DatePickerModeValue.LUNAR,
            day = current?.day ?: 1,
            month = current?.month ?: 1,
            year = current?.year ?: todayLunarYear,
            isLeapMonth = current?.isLeapMonth ?: false,
            firstYear = FIRST_YEAR,
            lastYear = todayLunarYear,
        )
        updateState { copy(date = date.copy(picker = picker)) }
        resolvePicker()
    }

    private fun showSolarPicker() {
        val current = state.value.date.deathDate?.let(LunarCalendar::toSolar) ?: LocalDate(today.year, 1, 1)
        val picker = datePickerOf(
            mode = DatePickerModeValue.SOLAR,
            day = current.day,
            month = current.month.number,
            year = current.year,
            isLeapMonth = false,
            firstYear = FIRST_YEAR,
            lastYear = today.year,
        )
        updateState { copy(date = date.copy(picker = picker)) }
        resolvePicker()
    }

    private fun changePickerDate(day: Int, month: Int, year: Int) {
        val picker = state.value.date.picker
        if (!picker.isVisible || year !in picker.firstYear..picker.lastYear || month !in 1..12) return
        if (picker.day == day && picker.month == month && picker.year == year) return
        updateState { copy(date = date.copy(picker = picker.withDate(day, month, year, picker.isLeapMonth))) }
        resolvePicker()
    }

    private fun toggleLeapMonth(isEnabled: Boolean) {
        val picker = state.value.date.picker
        if (!picker.canToggleLeapMonth || picker.isLeapMonth == isEnabled) return
        updateState { copy(date = date.copy(picker = picker.copy(isLeapMonth = isEnabled))) }
        resolvePicker()
    }

    private fun resolvePicker() {
        pickerJob?.cancel()
        pickerJob = viewModelScope.launch {
            state.value.date.picker.resolve(convertLunarToSolarUseCase, convertSolarToLunarUseCase)
                .onSuccess { resolved ->
                    val checked = resolved.takeUnless { (it.solarResult ?: today) > today }
                        ?: resolved.copy(lunarResult = null, resultText = "", error = DatePickerErrorUiModel.AfterToday)
                    updateState { copy(date = date.copy(picker = checked)) }
                }
                .onFailure { e -> log(tag).w(e) { "Resolve picked date failed" } }
        }
    }

    private fun confirmDate() {
        val picker = state.value.date.picker
        if (picker.error != null) return
        val lunar = picker.lunarResult ?: return
        updateState { copy(hasChanges = true, date = date.copy(picker = picker.copy(isVisible = false))) }
        showDeathDate(lunar)
    }

    private fun confirmSave() {
        val current = state.value
        if (current.isSaving || current.isLoading) return
        val fields = current.fields
        val input = DeceasedInput(
            id = args.deceasedId,
            fullName = fields.fullName,
            relation = fields.relation?.toRelation(),
            customRelation = fields.customRelation,
            deathDate = current.date.deathDate,
            photoPath = current.photo.photoPath,
            note = fields.note,
            reminder = current.reminder.toAnniversaryReminder(loaded?.reminder ?: AnniversaryReminder()),
        )
        updateState { copy(isSaving = true) }
        viewModelScope.launchNonCancellable {
            photoFileJob?.join()
            saveDeceasedUseCase(input, today)
                .onSuccess { result ->
                    when (result) {
                        is DeceasedSaveResult.Saved -> onSaved(input.copy(id = result.id), state.value.photo)
                        is DeceasedSaveResult.Invalid -> showErrors(result.errors)
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Save deceased failed" }
                    updateState { copy(isSaving = false) }
                    sendEffect(DeceasedFormEffect.Form.ShowMessage(DeceasedFormEffect.Form.Message.SAVE_FAILED))
                }
        }
    }

    private suspend fun onSaved(saved: DeceasedInput, photo: DeceasedPhotoState) {
        val deceasedId = saved.id ?: return
        val reminderDays = saved.reminder.daysBefore
        var photoPath = saved.photoPath
        photo.pendingTmpPath?.let { tmpPath ->
            portraitManager.commit(tmpPath, deceasedId)?.let { committed ->
                photoPath = committed
                saveDeceasedUseCase(saved.copy(photoPath = committed), today)
                    .onFailure { e -> log(tag).w(e) { "Save photo of deceased $deceasedId failed" } }
            }
        }
        photo.trashPath?.let { portraitManager.delete(it) }
        removedTmpPath?.let { portraitManager.delete(it) }
        updateState { copy(hasChanges = false) }
        if (args.deceasedId == null) {
            analytics.track(EVENT_DECEASED_ADDED, mapOf("has_photo" to (photoPath != null), "reminder_days" to reminderDays))
            sendEffect(DeceasedFormEffect.Form.NavigateToMemorial(deceasedId, reminderDays))
        } else {
            sendEffect(DeceasedFormEffect.Form.NavigateBack(DeceasedFormEffect.Form.Message.SAVED))
        }
    }

    private fun showErrors(errors: Set<DeceasedError>) {
        fun errorOf(vararg pairs: Pair<DeceasedError, FieldErrorValue>): FieldErrorValue? =
            pairs.firstOrNull { it.first in errors }?.second
        updateState {
            copy(
                isSaving = false,
                errorRevision = errorRevision + 1,
                fields = fields.copy(
                    fullNameError = errorOf(
                        DeceasedError.FULL_NAME_MISSING to FieldErrorValue.REQUIRED,
                        DeceasedError.FULL_NAME_TOO_LONG to FieldErrorValue.TOO_LONG,
                    ),
                    relationError = errorOf(DeceasedError.RELATION_MISSING to FieldErrorValue.REQUIRED),
                    customRelationError = errorOf(
                        DeceasedError.CUSTOM_RELATION_MISSING to FieldErrorValue.REQUIRED,
                        DeceasedError.CUSTOM_RELATION_TOO_LONG to FieldErrorValue.TOO_LONG,
                    ),
                ),
                date = date.copy(
                    dateError = errorOf(
                        DeceasedError.DEATH_DATE_MISSING to FieldErrorValue.REQUIRED,
                        DeceasedError.DEATH_YEAR_OUT_OF_RANGE to FieldErrorValue.YEAR_OUT_OF_RANGE,
                        DeceasedError.DEATH_DATE_NOT_EXISTING to FieldErrorValue.DATE_NOT_EXISTING,
                    ),
                ),
            )
        }
    }

    private fun pickPhoto() {
        if (state.value.photo.isPicking) return
        updateState { copy(photo = photo.copy(isPicking = true, showPortraitSheet = false)) }
        sendEffect(DeceasedFormEffect.Photo.RequestPhotoPicker)
    }

    private fun useCroppedPhoto(tmpPath: String) {
        val previous = state.value.photo.pendingTmpPath
        updateState { copy(hasChanges = true, photo = photo.copy(pendingTmpPath = tmpPath)) }
        loadPhoto(tmpPath)
        if (previous != null && previous != tmpPath) {
            viewModelScope.launchNonCancellable { portraitManager.delete(previous) }
        }
    }

    private fun loadPhoto(path: String) {
        viewModelScope.launch {
            val image = portraitManager.load(path, PHOTO_EDGE_PX)
            updateState { if (photo.currentPath == path) copy(photo = photo.copy(image = image)) else this }
        }
    }

    private fun removePhoto() {
        val photo = state.value.photo
        if (photo.currentPath == null) return
        removedTmpPath?.let { old -> viewModelScope.launchNonCancellable { portraitManager.delete(old) } }
        removedTmpPath = photo.pendingTmpPath
        updateState { copy(hasChanges = true, photo = this.photo.copy(pendingTmpPath = null, photoPath = null, image = null, showPortraitSheet = false)) }
        val savedPath = photo.photoPath
        if (savedPath != null) {
            photoFileJob = viewModelScope.launchNonCancellable {
                val trashPath = portraitManager.moveToTrash(savedPath)
                updateState { copy(photo = this.photo.copy(trashPath = trashPath)) }
            }
        }
        sendEffect(DeceasedFormEffect.Photo.ShowMessage)
    }

    private fun undoRemovePhotoResult(isUndone: Boolean) {
        if (!isUndone) return
        val tmpPath = removedTmpPath
        removedTmpPath = null
        updateState { copy(photo = photo.copy(pendingTmpPath = tmpPath ?: photo.pendingTmpPath)) }
        tmpPath?.let(::loadPhoto)
        val previous = photoFileJob
        photoFileJob = viewModelScope.launchNonCancellable {
            previous?.join()
            val trashPath = state.value.photo.trashPath ?: return@launchNonCancellable
            val restored = portraitManager.restoreFromTrash(trashPath)
            updateState { copy(photo = photo.copy(photoPath = restored, trashPath = null)) }
            if (tmpPath == null && restored != null) loadPhoto(restored)
        }
    }

    private fun confirmDiscard() {
        updateState { copy(showDiscardConfirm = false, hasChanges = false) }
        viewModelScope.launchNonCancellable {
            photoFileJob?.join()
            val photo = state.value.photo
            photo.pendingTmpPath?.let { portraitManager.delete(it) }
            removedTmpPath?.let { portraitManager.delete(it) }
            photo.trashPath?.let { portraitManager.restoreFromTrash(it) }
        }
        sendEffect(DeceasedFormEffect.Form.NavigateBack())
    }

    private fun navigateBack() {
        if (state.value.hasChanges) {
            updateState { copy(showDiscardConfirm = true) }
        } else {
            sendEffect(DeceasedFormEffect.Form.NavigateBack())
        }
    }

    companion object {
        const val EVENT_DECEASED_ADDED = "deceased_added"
        const val FIRST_YEAR = 1900
        const val FULL_NAME_MAX = 60
        const val CUSTOM_RELATION_MAX = 30
        const val NOTE_MAX = 500
        const val NOTE_COUNTER_FROM = 450
        const val MIN_DAYS_BEFORE = 1
        const val MAX_DAYS_BEFORE = 30
        const val PHOTO_EDGE_PX = 400
    }
}
