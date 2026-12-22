package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetMoonDayPrayerUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.badStarNames
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.clashingAgeNames
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.goodStarNames
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toCurrentHourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toDayDetailHeader
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.toHourUiModels
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.ShareKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toDayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailState
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_save_failed
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_saved
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_share_failed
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
            updateState { copy(date = this@DayDetailViewModel.date) }
            loadDay(date)
            val today = clock.now().toLocalDateTime(timeZone()).date
            analytics.track(EVENT_DAY_VIEW, mapOf("source" to SOURCE_DETAIL, "offset_days" to today.daysUntil(date)))
        }
    }

    override fun onIntent(intent: DayDetailIntent) = when (intent) {
        DayDetailIntent.NavigateBack -> sendEffect(DayDetailEffect.NavigateBack)
        DayDetailIntent.OpenPrayer -> openPrayer()
        DayDetailIntent.NavigateToEventForm -> navigateToEventForm()
        DayDetailIntent.ReloadDay -> reloadDay()
        DayDetailIntent.ShowShareDay -> showShareDay()
        DayDetailIntent.DismissShareDay -> updateState { copy(showShareDay = false, isPreparingImage = false) }
        DayDetailIntent.ShareImage -> prepareImage(ACTION_SHARE)
        DayDetailIntent.SaveImage -> prepareImage(ACTION_SAVE)
        is DayDetailIntent.ShareImageResult -> imageShareResult(intent.isSuccess)
        is DayDetailIntent.SaveImageResult -> imageSaved(intent.isSuccess)
    }

    private fun showShareDay() {
        if (state.value.leaf != null) updateState { copy(showShareDay = true) }
    }

    private fun prepareImage(action: String) {
        if (!state.value.showShareDay || state.value.isPreparingImage) return
        updateState { copy(isPreparingImage = true) }
        analytics.track(EVENT_SHARE_DAY, mapOf("kind" to ShareKindValue.DAY.id, "action" to action))
        sendEffect(if (action == ACTION_SHARE) DayDetailEffect.ShareImage else DayDetailEffect.SaveImage)
    }

    private fun imageShareResult(isSuccess: Boolean) {
        updateState { copy(showShareDay = showShareDay && isSuccess, isPreparingImage = false) }
        if (!isSuccess) sendEffect(DayDetailEffect.ShowMessage(Res.string.today_image_share_failed))
    }

    private fun imageSaved(isSuccess: Boolean) {
        updateState { copy(showShareDay = false, isPreparingImage = false) }
        sendEffect(DayDetailEffect.ShowMessage(if (isSuccess) Res.string.today_image_saved else Res.string.today_image_save_failed))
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
                    val currentHour = if (isToday) LunarCalendar.hourChi(now.time) else null
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            leaf = info.toDayLeafUiModel(currentHour),
                            header = info.toDayDetailHeader(isToday),
                            goodHours = info.almanac.toHourUiModels(),
                            currentHour = currentHour?.toCurrentHourUiModel(),
                            prayerShortcut = prayerId?.let { PrayerShortcutUiModel(it, isFullMoon = lunarDay == 15) },
                            goodFor = info.almanac.officer?.goodFor.orEmpty(),
                            avoidFor = info.almanac.officer?.avoidFor.orEmpty(),
                            goodStars = info.almanac.goodStarNames(),
                            badStars = info.almanac.badStarNames(),
                            clashingAges = info.almanac.clashingAgeNames(),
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
        sendEffect(DayDetailEffect.NavigateToPrayer(prayer.prayerId, date.toString()))
    }

    private fun navigateToEventForm() {
        val date = date ?: return
        sendEffect(DayDetailEffect.NavigateToEventForm(date.toString()))
    }

    companion object {
        const val EVENT_DAY_VIEW = "day_view"
        const val SOURCE_DETAIL = "detail"
        const val EVENT_SHARE_DAY = "share_day"
        const val ACTION_SHARE = "share"
        const val ACTION_SAVE = "save"
    }
}
