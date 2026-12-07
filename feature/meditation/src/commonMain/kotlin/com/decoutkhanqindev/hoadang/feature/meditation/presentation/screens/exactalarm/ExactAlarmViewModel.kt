package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.exact_alarm_enabled
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class ExactAlarmViewModel(
    private val planBellsUseCase: PlanBellsUseCase,
    private val bellManager: BellManager,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<ExactAlarmState, ExactAlarmIntent, ExactAlarmEffect>(ExactAlarmState()) {
    private var isWaitingForPermission = false

    init {
        viewModelScope.launch {
            planBellsUseCase(clock.now().toLocalDateTime(timeZone()))
                .onSuccess { plan -> updateState { copy(nextAt = plan.nextAt?.time) } }
                .onFailure { e -> log(tag).w(e) { "Plan bells failed" } }
        }
        viewModelScope.launch {
            bellManager.canScheduleExact.collectCatching(
                block = { canSchedule -> exactAlarmChanged(canSchedule) },
                catch = { e -> log(tag).w(e) { "Observe exact alarm failed" } },
            )
        }
    }

    override fun onIntent(intent: ExactAlarmIntent) = when (intent) {
        ExactAlarmIntent.OpenExactAlarmSettings -> sendEffect(ExactAlarmEffect.OpenExactAlarmSettings)
        ExactAlarmIntent.NavigateBack -> sendEffect(ExactAlarmEffect.NavigateBack)
    }

    private fun exactAlarmChanged(canSchedule: Boolean) {
        if (!canSchedule) {
            isWaitingForPermission = true
            return
        }
        if (!isWaitingForPermission) return
        isWaitingForPermission = false
        sendEffect(ExactAlarmEffect.ShowMessage(Res.string.exact_alarm_enabled))
        sendEffect(ExactAlarmEffect.NavigateBack)
    }
}
