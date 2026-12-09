package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertLunarToSolarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ConvertSolarToLunarUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.PreviewAnniversaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerErrorUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.DeceasedFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.DeceasedFormViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class DeceasedFormViewModelTest {
    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    private class Subject(
        val viewModel: DeceasedFormViewModel,
        val deceased: FakeDeceasedRepository,
        val portraits: FakePortraitManager,
        val analytics: FakeAnalytics,
        val effects: List<DeceasedFormEffect>,
    )

    private val baNoi = Deceased(
        id = 1,
        fullName = "Nguyễn Thị Lan",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(8, 11, 1998, false),
        photoPath = "portraits/1.jpg",
        note = "Bà thích hoa cúc vàng.",
        reminder = AnniversaryReminder(daysBefore = 3),
    )

    private fun formTest(
        args: DeceasedFormArgs = DeceasedFormArgs(),
        deceasedList: List<Deceased> = listOf(baNoi),
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val calendar = FakeCalendarRepository()
            val deceased = FakeDeceasedRepository(deceasedList)
            val analytics = FakeAnalytics()
            val portraits = FakePortraitManager()
            val viewModel = DeceasedFormViewModel(
                args = args,
                getDeceasedUseCase = GetDeceasedUseCase(deceased),
                saveDeceasedUseCase = SaveDeceasedUseCase(deceased, FakeReminderScheduler(), FakeWidgetUpdater()),
                previewAnniversaryUseCase = PreviewAnniversaryUseCase(FakeContentRepository()),
                convertLunarToSolarUseCase = ConvertLunarToSolarUseCase(calendar),
                convertSolarToLunarUseCase = ConvertSolarToLunarUseCase(calendar),
                portraitManager = portraits,
                analytics = analytics,
                clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
                timeZone = { TimeZone.UTC },
            )
            val effects = mutableListOf<DeceasedFormEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, deceased, portraits, analytics, effects))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, vararg intents: DeceasedFormIntent) {
        intents.forEach { subject.viewModel.onIntent(it) }
        runCurrent()
    }

    private val Subject.state: DeceasedFormState get() = viewModel.state.value

    private val prefill = DeceasedFormArgs(prefill = LunarDate(8, 11, 1998, false))

    @Test
    fun `F04-4 a lunar date from the converter fills the death date and this year`() = formTest(args = prefill) { subject ->
        val date = subject.state.date

        assertEquals("8 tháng 11 năm Mậu Dần", date.deathLunarFull)
        assertEquals("Thứ Bảy 26/12/1998", date.deathSolarText)
        assertEquals("Thứ Tư 16/12/2026", date.thisYear?.nextDateText)
        assertEquals(28, date.thisYear?.yearNumber)
        assertEquals(LocalDate(2026, 12, 16), subject.state.reminder.nextDate)
        assertFalse(subject.state.hasChanges)
    }

    @Test
    fun `F04-4 saving a new deceased twice writes once and opens its page`() = formTest(args = prefill, deceasedList = emptyList()) { subject ->
        send(
            subject,
            DeceasedFormIntent.Field.ChangeFullName("Nguyễn Thị Lan"),
            DeceasedFormIntent.Field.SelectRelation(RelationValue.PATERNAL_GRANDMOTHER),
            DeceasedFormIntent.Form.ConfirmSave,
            DeceasedFormIntent.Form.ConfirmSave,
        )

        assertEquals(1, subject.deceased.all.value.size)
        assertEquals(LunarDate(8, 11, 1998, false), subject.deceased.all.value.first().deathDate)
        assertEquals(listOf(DeceasedFormEffect.Form.NavigateToMemorial(1, 7)), subject.effects)
        assertEquals(listOf("deceased_added" to mapOf<String, Any?>("has_photo" to false, "reminder_days" to 7)), subject.analytics.events)
        assertFalse(subject.state.hasChanges)
    }

    @Test
    fun `F04-4 editing loads the saved values then saves and goes back`() = formTest(args = DeceasedFormArgs(deceasedId = 1)) { subject ->
        assertTrue(subject.state.isEditing)
        assertEquals("Nguyễn Thị Lan", subject.state.fields.fullName)
        assertEquals(RelationValue.PATERNAL_GRANDMOTHER, subject.state.fields.relation)
        assertEquals(3, subject.state.reminder.daysBefore)

        send(subject, DeceasedFormIntent.Field.ChangeFullName("Nguyễn Thị Hoa"), DeceasedFormIntent.Form.ConfirmSave)

        assertEquals("Nguyễn Thị Hoa", subject.deceased.all.value.single().fullName)
        assertEquals(DeceasedFormEffect.Form.NavigateBack(DeceasedFormEffect.Form.Message.SAVED), subject.effects.last())
        assertTrue(subject.analytics.events.isEmpty())
    }

    @Test
    fun `F04-4 saving without a name and a date marks both and writes nothing`() = formTest(deceasedList = emptyList()) { subject ->
        send(subject, DeceasedFormIntent.Field.SelectRelation(RelationValue.MOTHER), DeceasedFormIntent.Form.ConfirmSave)

        assertEquals(FieldErrorValue.REQUIRED, subject.state.fields.fullNameError)
        assertEquals(FieldErrorValue.REQUIRED, subject.state.date.dateError)
        assertNull(subject.state.fields.relationError)
        assertEquals(1, subject.state.errorRevision)
        assertFalse(subject.state.isSaving)
        assertTrue(subject.deceased.all.value.isEmpty())
        assertTrue(subject.effects.isEmpty())
    }

    @Test
    fun `F04-3 the other relation needs a name to call by`() = formTest(args = prefill, deceasedList = emptyList()) { subject ->
        send(
            subject,
            DeceasedFormIntent.Field.ChangeFullName("Nguyễn Văn An"),
            DeceasedFormIntent.Field.SelectRelation(RelationValue.OTHER),
            DeceasedFormIntent.Form.ConfirmSave,
        )

        assertEquals(FieldErrorValue.REQUIRED, subject.state.fields.customRelationError)

        send(subject, DeceasedFormIntent.Field.ChangeCustomRelation("Chú Ba"), DeceasedFormIntent.Form.ConfirmSave)

        assertEquals("Chú Ba", subject.deceased.all.value.single().customRelation)
    }

    @Test
    fun `typing past the limits is cut`() = formTest { subject ->
        send(
            subject,
            DeceasedFormIntent.Field.ChangeFullName("a".repeat(70)),
            DeceasedFormIntent.Field.ChangeNote("b".repeat(600)),
        )

        assertEquals(60, subject.state.fields.fullName.length)
        assertEquals(500, subject.state.fields.note.length)
    }

    @Test
    fun `F04-5 the leap month turns on only in the month the year has it`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Date.ShowLunarDatePicker, DeceasedFormIntent.Date.ChangePickerDate(8, 5, 1998))
        assertTrue(subject.state.date.picker.canToggleLeapMonth)

        send(subject, DeceasedFormIntent.Date.ToggleLeapMonth(isEnabled = true))
        assertTrue(subject.state.date.picker.isLeapMonth)

        send(subject, DeceasedFormIntent.Date.ChangePickerDate(8, 11, 1998))
        assertFalse(subject.state.date.picker.isLeapMonth)
        assertFalse(subject.state.date.picker.canToggleLeapMonth)
    }

    @Test
    fun `F04-5 day 30 of a short month is an error and cannot be confirmed`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Date.ShowLunarDatePicker, DeceasedFormIntent.Date.ChangePickerDate(30, 11, 1998))

        assertEquals(DatePickerErrorUiModel.DateNotExisting("tháng 11", "Mậu Dần", 29), subject.state.date.picker.error)

        send(subject, DeceasedFormIntent.Date.ConfirmDate)

        assertTrue(subject.state.date.picker.isVisible)
        assertNull(subject.state.date.deathDate)
    }

    @Test
    fun `F04-5 a solar date fills the lunar death date`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Date.ShowSolarDatePicker, DeceasedFormIntent.Date.ChangePickerDate(26, 12, 1998))

        assertEquals("8 tháng 11 năm Mậu Dần", subject.state.date.picker.resultText)

        send(subject, DeceasedFormIntent.Date.ConfirmDate)

        assertFalse(subject.state.date.picker.isVisible)
        assertEquals(LunarDate(8, 11, 1998, false), subject.state.date.deathDate)
        assertTrue(subject.state.hasChanges)
    }

    @Test
    fun `a death date after today is an error`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Date.ShowSolarDatePicker, DeceasedFormIntent.Date.ChangePickerDate(20, 12, 2026))

        assertEquals(DatePickerErrorUiModel.AfterToday, subject.state.date.picker.error)
    }

    @Test
    fun `F04-6 the reminder sheet keeps changes only after done`() = formTest(args = prefill) { subject ->
        send(subject, DeceasedFormIntent.Reminder.ShowReminderSheet, DeceasedFormIntent.Reminder.ChangeReminderDays(3))
        assertEquals(LocalDate(2026, 12, 16), subject.state.reminderSheet.nextDate)
        send(subject, DeceasedFormIntent.Reminder.DismissReminderSheet)
        assertEquals(7, subject.state.reminder.daysBefore)

        send(subject, DeceasedFormIntent.Reminder.ShowReminderSheet, DeceasedFormIntent.Reminder.ChangeReminderDays(0))
        assertEquals(1, subject.state.reminderSheet.daysBefore)
        send(subject, DeceasedFormIntent.Reminder.ChangeReminderDays(31), DeceasedFormIntent.Reminder.ConfirmReminder)

        assertEquals(30, subject.state.reminder.daysBefore)
        assertFalse(subject.state.reminderSheet.isVisible)
        assertTrue(subject.state.hasChanges)
    }

    @Test
    fun `F04-17 leaving with changes asks first`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Field.ChangeFullName("Lan"), DeceasedFormIntent.Form.NavigateBack)
        assertTrue(subject.state.showDiscardConfirm)
        assertTrue(subject.effects.isEmpty())

        send(subject, DeceasedFormIntent.Form.DismissDiscard)
        assertFalse(subject.state.showDiscardConfirm)

        send(subject, DeceasedFormIntent.Form.NavigateBack, DeceasedFormIntent.Form.ConfirmDiscard)
        assertEquals(listOf(DeceasedFormEffect.Form.NavigateBack()), subject.effects)
    }

    @Test
    fun `leaving without changes goes back at once`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Form.NavigateBack)

        assertFalse(subject.state.showDiscardConfirm)
        assertEquals(listOf(DeceasedFormEffect.Form.NavigateBack()), subject.effects)
    }

    @Test
    fun `a deceased removed before editing closes the form with a message`() = formTest(args = DeceasedFormArgs(deceasedId = 9)) { subject ->
        assertEquals(
            listOf(DeceasedFormEffect.Form.NavigateBack(DeceasedFormEffect.Form.Message.ITEM_MISSING)),
            subject.effects,
        )
    }

    @Test
    fun `F04-18 a picked photo opens the crop and a crop result becomes the pending photo`() = formTest { subject ->
        send(subject, DeceasedFormIntent.Photo.PickPhoto)
        assertEquals(DeceasedFormEffect.Photo.RequestPhotoPicker, subject.effects.last())
        assertTrue(subject.state.photo.isPicking)

        send(subject, DeceasedFormIntent.Photo.PhotoPickerResult("portraits/tmp/source-1"))
        assertFalse(subject.state.photo.isPicking)
        assertEquals(DeceasedFormEffect.Photo.NavigateToPortraitCrop("portraits/tmp/source-1"), subject.effects.last())

        send(subject, DeceasedFormIntent.Photo.PortraitCropResult("portraits/tmp/a.jpg"))
        send(subject, DeceasedFormIntent.Photo.PortraitCropResult("portraits/tmp/b.jpg"))

        assertEquals("portraits/tmp/b.jpg", subject.state.photo.pendingTmpPath)
        assertEquals(listOf("portraits/tmp/a.jpg"), subject.portraits.deleted)
        assertTrue(subject.state.hasChanges)
    }

    @Test
    fun `F04-20 a new deceased with a photo saves the committed photo and reports it`() = formTest(args = prefill, deceasedList = emptyList()) { subject ->
        send(
            subject,
            DeceasedFormIntent.Field.ChangeFullName("Nguyễn Thị Lan"),
            DeceasedFormIntent.Field.SelectRelation(RelationValue.PATERNAL_GRANDMOTHER),
            DeceasedFormIntent.Photo.PortraitCropResult("portraits/tmp/a.jpg"),
            DeceasedFormIntent.Form.ConfirmSave,
        )

        assertEquals("portraits/1.jpg", subject.deceased.all.value.single().photoPath)
        assertEquals(true, subject.analytics.events.single().second["has_photo"])
    }

    @Test
    fun `removing the saved photo can be undone`() = formTest(args = DeceasedFormArgs(deceasedId = 1)) { subject ->
        send(subject, DeceasedFormIntent.Photo.ShowPortraitSheet, DeceasedFormIntent.Photo.RemovePhoto)

        assertNull(subject.state.photo.currentPath)
        assertEquals("portraits/tmp/1.jpg", subject.state.photo.trashPath)
        assertFalse(subject.state.photo.showPortraitSheet)
        assertEquals(DeceasedFormEffect.Photo.ShowMessage, subject.effects.last())

        send(subject, DeceasedFormIntent.Photo.UndoRemovePhotoResult(isUndone = true))

        assertEquals("portraits/1.jpg", subject.state.photo.photoPath)
        assertNull(subject.state.photo.trashPath)
    }

    @Test
    fun `saving after removing the photo clears it and deletes the trash`() = formTest(args = DeceasedFormArgs(deceasedId = 1)) { subject ->
        send(
            subject,
            DeceasedFormIntent.Photo.RemovePhoto,
            DeceasedFormIntent.Photo.UndoRemovePhotoResult(isUndone = false),
            DeceasedFormIntent.Form.ConfirmSave,
        )

        assertNull(subject.deceased.all.value.single().photoPath)
        assertEquals(listOf("portraits/tmp/1.jpg"), subject.portraits.deleted)
    }

    @Test
    fun `F04-17 discarding drops the new photo`() = formTest { subject ->
        send(
            subject,
            DeceasedFormIntent.Photo.PortraitCropResult("portraits/tmp/a.jpg"),
            DeceasedFormIntent.Form.NavigateBack,
            DeceasedFormIntent.Form.ConfirmDiscard,
        )

        assertEquals(listOf("portraits/tmp/a.jpg"), subject.portraits.deleted)
        assertEquals(DeceasedFormEffect.Form.NavigateBack(), subject.effects.last())
    }
}
