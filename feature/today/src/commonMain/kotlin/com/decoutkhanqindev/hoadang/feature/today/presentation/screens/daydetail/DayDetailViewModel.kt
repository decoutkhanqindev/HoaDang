package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetMoonDayPrayerUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toCurrentHourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toDayDetailHeader
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toHourUiModels
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class DayDetailViewModel(
    dateIso: String,
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val getMoonDayPrayerUseCase: GetMoonDayPrayerUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<DayDetailState, DayDetailIntent, DayDetailEffect>(DayDetailState()) {
    private val date: LocalDate? = LocalDate.Formats.ISO.parseOrNull(dateIso)
    private var loadJob: Job? = null

    init {
        if (date == null) {
            log(tag).w { "Invalid day $dateIso" }
            updateState { copy(isLoading = false, hasError = true) }
        } else {
            updateState { copy(date = date) }
            loadDay(date)
            val today = clock.now().toLocalDateTime(timeZone()).date
            analytics.track(EVENT_DAY_VIEW, mapOf("source" to SOURCE_DETAIL, "offset_days" to today.daysUntil(date)))
        }
    }

    override fun onIntent(intent: DayDetailIntent) = when (intent) {
        DayDetailIntent.NavigateBack -> send(DayDetailEffect.NavigateBack)
        DayDetailIntent.OpenPrayer -> openPrayer()
        DayDetailIntent.NavigateToEventForm -> navigateToEventForm()
        DayDetailIntent.ReloadDay -> reloadDay()
    }

    private fun reloadDay() {
        val date = date ?: return
        updateState { copy(isLoading = true, hasError = false) }
        loadDay(date)
    }

    private fun loadDay(date: LocalDate) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            getCalendarDayUseCase(date)
                .onSuccess { info ->
                    val now = clock.now().toLocalDateTime(timeZone())
                    val isToday = now.date == date
                    val lunarDay = info.day.lunar.day
                    val prayerId = if (lunarDay == 1 || lunarDay == 15) {
                        getMoonDayPrayerUseCase(lunarDay).getOrNull()
                    } else {
                        null
                    }
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            header = info.toDayDetailHeader(isToday),
                            goodHours = info.almanac.toHourUiModels(),
                            currentHour = if (isToday) LunarCalendar.hourChi(now.time).toCurrentHourUiModel() else null,
                            prayerShortcut = prayerId?.let { PrayerShortcutUiModel(it, isFullMoon = lunarDay == 15) },
                        )
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read day $date failed" }
                    updateState { copy(isLoading = false, hasError = true) }
                }
        }
    }

    private fun openPrayer() {
        val prayer = state.value.prayerShortcut ?: return
        val date = date ?: return
        send(DayDetailEffect.NavigateToPrayer(prayer.prayerId, date.toString()))
    }

    private fun navigateToEventForm() {
        val date = date ?: return
        send(DayDetailEffect.NavigateToEventForm(date.toString()))
    }

    private fun send(effect: DayDetailEffect) {
        viewModelScope.launch { sendEffect(effect) }
    }

    companion object {
        const val EVENT_DAY_VIEW = "day_view"
        const val SOURCE_DETAIL = "detail"
    }
}
