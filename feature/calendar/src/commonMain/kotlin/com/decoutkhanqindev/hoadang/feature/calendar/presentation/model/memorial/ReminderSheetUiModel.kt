package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_row
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_row_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_sheet_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_summary
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_summary_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_afternoon
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_evening
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_time_morning
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource

data class ReminderSheetUiModel(
    val isVisible: Boolean = false,
    val daysBefore: Int = 7,
    val minuteOfDay: Int = 540,
    val isEveningEnabled: Boolean? = true,
    val eveningMinuteOfDay: Int = 1080,
    val nextDate: LocalDate? = null,
    val today: LocalDate? = null,
)

val ReminderSheetUiModel.remindDate: LocalDate?
    get() = nextDate?.minus(daysBefore, DateTimeUnit.DAY)?.takeUnless { today != null && it < today }

val ReminderSheetUiModel.eveningDate: LocalDate?
    get() = nextDate?.minus(1, DateTimeUnit.DAY)?.takeUnless { today != null && it < today }

fun AnniversaryReminder.toReminderSheetUiModel(nextDate: LocalDate?, today: LocalDate?): ReminderSheetUiModel = ReminderSheetUiModel(
    daysBefore = daysBefore,
    minuteOfDay = time.hour * 60 + time.minute,
    isEveningEnabled = isEveningBeforeEnabled,
    eveningMinuteOfDay = eveningTime.hour * 60 + eveningTime.minute,
    nextDate = nextDate,
    today = today,
)

fun ReminderSheetUiModel.toAnniversaryReminder(base: AnniversaryReminder = AnniversaryReminder()): AnniversaryReminder = base.copy(
    daysBefore = daysBefore,
    time = LocalTime(minuteOfDay / 60, minuteOfDay % 60),
    isEveningBeforeEnabled = isEveningEnabled ?: base.isEveningBeforeEnabled,
)

private fun clockText(minuteOfDay: Int): String = timeShort(LocalTime(minuteOfDay / 60, minuteOfDay % 60))

@Composable
fun ReminderSheetUiModel.timeLabel(): String {
    val period = when (minuteOfDay / 60) {
        in 0..11 -> Res.string.memorial_reminder_time_morning
        in 12..17 -> Res.string.memorial_reminder_time_afternoon
        else -> Res.string.memorial_reminder_time_evening
    }
    return stringResource(period, clockText(minuteOfDay))
}

@Composable
fun ReminderSheetUiModel.eveningLine(): String =
    eveningDate?.let { stringResource(Res.string.memorial_reminder_sheet_evening, clockText(eveningMinuteOfDay), weekdayName(it), dayMonth(it)) }
        .orEmpty()

@Composable
fun ReminderSheetUiModel.summary(): String? {
    val time = clockText(minuteOfDay)
    val evening = eveningDate.takeIf { isEveningEnabled == true }
    val remind = remindDate
    return when {
        remind != null && evening != null -> stringResource(
            Res.string.memorial_reminder_summary_evening,
            time,
            weekdayName(remind),
            dayMonth(remind),
            clockText(eveningMinuteOfDay),
            weekdayName(evening),
            dayMonth(evening),
        )
        remind != null -> stringResource(Res.string.memorial_reminder_summary, time, weekdayName(remind), dayMonth(remind))
        evening != null -> stringResource(Res.string.memorial_reminder_summary, clockText(eveningMinuteOfDay), weekdayName(evening), dayMonth(evening))
        else -> null
    }
}

@Composable
fun ReminderSheetUiModel.rowText(): String = if (isEveningEnabled == true) {
    stringResource(Res.string.memorial_reminder_row_evening, daysBefore, clockText(minuteOfDay), clockText(eveningMinuteOfDay))
} else {
    stringResource(Res.string.memorial_reminder_row, daysBefore, clockText(minuteOfDay))
}
