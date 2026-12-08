package com.decoutkhanqindev.hoadang.feature.occasion

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.reminder.OccasionToggleUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.FestivalRemindersViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersIntent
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
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalCoroutinesApi::class)
class FestivalRemindersViewModelTest {
    private class Subject(
        val viewModel: FestivalRemindersViewModel,
        val reminders: FakeReminderSettingsRepository,
        val scheduler: FakeReminderScheduler,
        val effects: List<FestivalRemindersEffect>,
    )

    private fun remindersTest(block: suspend TestScope.(Subject) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val reminders = FakeReminderSettingsRepository()
            val scheduler = FakeReminderScheduler()
            val viewModel = FestivalRemindersViewModel(
                observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminders),
                saveReminderSettingsUseCase = SaveReminderSettingsUseCase(reminders, scheduler),
                toggleOccasionReminderUseCase = ToggleOccasionReminderUseCase(reminders, scheduler),
                getReminderOccasionsUseCase = GetReminderOccasionsUseCase(FakeOccasionRepository(occasions())),
            )
            val effects = mutableListOf<FestivalRemindersEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(Subject(viewModel, reminders, scheduler, effects))
            } finally {
                viewModel.viewModelScope.cancel()
                runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `yearly occasions keep the pack order and default switches`() = remindersTest { subject ->
        assertEquals(
            listOf(
                OccasionToggleUiModel("tet_nguyen_dan", "Tết Nguyên Đán", "mùng 1 tháng Giêng", null, null, true),
                OccasionToggleUiModel("thanh_minh", "Tết Thanh Minh", null, "Thanh minh", null, false),
                OccasionToggleUiModel("tet_ong_tao", "Tết ông Công ông Táo", "23 tháng Chạp", null, null, true),
            ),
            subject.state.items,
        )
        assertEquals(2, subject.state.enabledCount)
        assertEquals(3, subject.state.totalCount)
        assertEquals(listOf(7, 1), subject.state.daysBefore)
        assertEquals(LocalTime(9, 0), subject.state.time)
    }

    @Test
    fun `switching one occasion saves it and replans reminders`() = remindersTest { subject ->
        subject.viewModel.onIntent(FestivalRemindersIntent.ToggleOccasion("thanh_minh", true))
        runCurrent()

        assertEquals(true, subject.reminders.reminderSettings().occasionEnabled["thanh_minh"])
        assertEquals(1, subject.scheduler.rescheduleCount)
        assertEquals(3, subject.state.enabledCount)
    }

    @Test
    fun `turning all off keeps each choice and blocks single switches`() = remindersTest { subject ->
        subject.viewModel.onIntent(FestivalRemindersIntent.ToggleOccasion("tet_ong_tao", false))
        runCurrent()
        subject.viewModel.onIntent(FestivalRemindersIntent.ToggleAll(false))
        runCurrent()
        subject.viewModel.onIntent(FestivalRemindersIntent.ToggleOccasion("thanh_minh", true))
        runCurrent()

        val saved = subject.reminders.reminderSettings()
        assertFalse(saved.isOccasionsEnabled)
        assertEquals(mapOf("tet_ong_tao" to false), saved.occasionEnabled)
        assertFalse(subject.state.isAllEnabled)
        assertEquals(2, subject.scheduler.rescheduleCount)
    }

    @Test
    fun `back emits navigate back`() = remindersTest { subject ->
        subject.viewModel.onIntent(FestivalRemindersIntent.NavigateBack)
        runCurrent()

        assertEquals(listOf<FestivalRemindersEffect>(FestivalRemindersEffect.NavigateBack), subject.effects)
    }

    private fun occasions(): List<Occasion> {
        val samples = sampleOccasions().associateBy { it.id }
        return listOf(
            samples.getValue("mung1"),
            samples.getValue("tet_nguyen_dan"),
            samples.getValue("tet_nguyen_dan").copy(
                id = "thanh_minh",
                name = "Tết Thanh Minh",
                rule = OccasionDateRule.SolarTermDay(SolarTerm.THANH_MINH),
                isReminderDefault = false,
            ),
            samples.getValue("tet_ong_tao"),
        )
    }
}
