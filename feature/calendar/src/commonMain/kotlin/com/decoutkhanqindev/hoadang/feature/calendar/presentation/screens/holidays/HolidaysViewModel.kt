package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetHolidaysUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.toHolidayGroups
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.toHolidayRowUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class HolidaysViewModel(
    private val getHolidaysUseCase: GetHolidaysUseCase,
    private val getContentInfoUseCase: GetContentInfoUseCase,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<HolidaysState, HolidaysIntent, HolidaysEffect>(HolidaysState()) {
    private var loadJob: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: HolidaysIntent) = when (intent) {
        is HolidaysIntent.TogglePastHolidays -> updateState { copy(isPastExpanded = intent.isExpanded) }
        is HolidaysIntent.NavigateToFestival -> sendEffect(HolidaysEffect.NavigateToFestival(intent.occasionId))
        HolidaysIntent.NavigateBack -> sendEffect(HolidaysEffect.NavigateBack)
        HolidaysIntent.Retry -> load()
    }

    private fun load() {
        val today = clock.now().toLocalDateTime(timeZone()).date
        updateState { copy(isLoading = true, hasError = false, currentYear = today.year) }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val info = getContentInfoUseCase()
                .onFailure { e -> log(tag).w(e) { "Read content info failed" } }
                .getOrNull()
            getHolidaysUseCase(today, MONTHS)
                .onSuccess { items ->
                    val rows = items.map { it.toHolidayRowUiModel() }
                    val upcoming = rows.filterNot { it.isPast }
                    val years = upcoming.map { it.date.year }.distinct().sorted()
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            updatedAt = info?.holidaysUpdatedAt,
                            yearsWithoutDayOffData = info?.let { years.filterNot { year -> year in it.holidayYears } }.orEmpty(),
                            groups = upcoming.toHolidayGroups(),
                            pastRows = rows.filter { it.isPast && it.date.year == today.year },
                        )
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Read holidays failed" }
                    updateState { copy(isLoading = false, hasError = true) }
                }
        }
    }

    companion object {
        const val MONTHS = 12
    }
}
