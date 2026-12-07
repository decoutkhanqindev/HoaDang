package com.decoutkhanqindev.hoadang.feature.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.ExactAlarmViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmIntent
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_enabled
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class ExactAlarmViewModelTest {
    private fun exactAlarmTest(
        bells: FakeBellManager,
        block: suspend TestScope.(ExactAlarmViewModel, List<ExactAlarmEffect>) -> Unit,
    ) = viewModelTest(
        create = {
            ExactAlarmViewModel(
                planBellsUseCase = PlanBellsUseCase(FakeMindfulnessSettingsRepository(), NotificationLimits(60, null, null)),
                bellManager = bells,
                clock = SchedulerClock(instantAt("2026-12-08T10:12"), testScheduler),
                timeZone = { TimeZone.UTC },
            )
        },
        effects = { it.effect },
        block = block,
    )

    @Test
    fun `the screen shows the next bell time`() = exactAlarmTest(FakeBellManager(canScheduleExact = false)) { viewModel, _ ->
        assertEquals(LocalTime(10, 30), viewModel.state.value.nextAt)
    }

    @Test
    fun `F11-11 granting the permission shows a toast and goes back`() {
        val bells = FakeBellManager(canScheduleExact = false)
        exactAlarmTest(bells) { _, effects ->
            assertEquals(emptyList(), effects)

            bells.canScheduleExact.value = true
            runCurrent()

            assertEquals(listOf(ExactAlarmEffect.ShowMessage(Res.string.exact_alarm_enabled), ExactAlarmEffect.NavigateBack), effects)
        }
    }

    @Test
    fun `an exact alarm already allowed does not leave on its own`() = exactAlarmTest(FakeBellManager(canScheduleExact = true)) { viewModel, effects ->
        viewModel.onIntent(ExactAlarmIntent.OpenExactAlarmSettings)
        runCurrent()

        assertEquals(listOf<ExactAlarmEffect>(ExactAlarmEffect.OpenExactAlarmSettings), effects)
    }
}
