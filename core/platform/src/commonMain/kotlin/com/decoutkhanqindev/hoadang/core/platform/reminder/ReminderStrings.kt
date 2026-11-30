package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationKind
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_anniversary_body
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_anniversary_countdown_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_anniversary_today_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_anniversary_tomorrow_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_countdown_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_event_body
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_moon_body
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_moon_eve_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_moon_morning_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_occasion_body
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_today_title
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_tomorrow_title
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.getString

data class ReminderStrings(
    val moonEveTitle: String,
    val moonMorningTitle: String,
    val moonBody: String,
    val countdownTitle: String,
    val tomorrowTitle: String,
    val todayTitle: String,
    val anniversaryCountdownTitle: String,
    val anniversaryTomorrowTitle: String,
    val anniversaryTodayTitle: String,
    val anniversaryBody: String,
    val occasionBody: String,
    val eventBody: String,
) {
    fun contentOf(notification: PlannedNotification, zone: TimeZone): ReminderContent {
        val lunar = notification.lunar
        val date = notification.date
        val name = notification.name.orEmpty()
        val isMoonDay = notification.kind == NotificationKind.MOON_DAY_EVE ||
            notification.kind == NotificationKind.MOON_DAY_MORNING
        val title = when (notification.kind) {
            NotificationKind.MOON_DAY_EVE -> moonEveTitle.fill(
                lunarDayName(lunar.day),
                lunarMonthName(lunar.month, lunar.isLeapMonth),
                weekdayName(date).replaceFirstChar { it.lowercase() },
            )
            NotificationKind.MOON_DAY_MORNING ->
                moonMorningTitle.fill(lunarDayName(lunar.day), lunarMonthName(lunar.month, lunar.isLeapMonth))
            NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING -> when (notification.daysBefore) {
                0 -> anniversaryTodayTitle.fill(name)
                1 -> anniversaryTomorrowTitle.fill(name)
                else -> anniversaryCountdownTitle.fill(notification.daysBefore.toString(), name)
            }
            NotificationKind.OCCASION, NotificationKind.PERSONAL_EVENT -> when (notification.daysBefore) {
                0 -> todayTitle.fill(name)
                1 -> tomorrowTitle.fill(name)
                else -> countdownTitle.fill(notification.daysBefore.toString(), name)
            }
        }
        val body = when (notification.kind) {
            NotificationKind.MOON_DAY_EVE, NotificationKind.MOON_DAY_MORNING -> moonBody.fill(lunarDayName(lunar.day))
            NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING -> anniversaryBody.fill(
                lunarDayMonth(lunar.day, lunar.month, lunar.isLeapMonth),
                weekdayName(date),
                dayMonth(date),
            )
            NotificationKind.OCCASION -> occasionBody.fill(
                lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
                weekdayName(date),
                solarDate(date),
            )
            NotificationKind.PERSONAL_EVENT -> eventBody.fill(weekdayName(date), solarDate(date))
        }
        return ReminderContent(
            id = notification.id,
            atEpochMillis = notification.at.toInstant(zone).toEpochMilliseconds(),
            title = title,
            body = body,
            channel = ReminderChannel.of(notification.kind),
            link = NotificationLink.Target(notification.target),
            hasSutraAction = isMoonDay,
        )
    }

    private fun String.fill(vararg args: String): String =
        args.foldIndexed(this) { index, text, arg -> text.replace("%${index + 1}\$s", arg) }

    companion object {
        suspend fun load(): ReminderStrings = ReminderStrings(
            moonEveTitle = getString(Res.string.reminder_moon_eve_title),
            moonMorningTitle = getString(Res.string.reminder_moon_morning_title),
            moonBody = getString(Res.string.reminder_moon_body),
            countdownTitle = getString(Res.string.reminder_countdown_title),
            tomorrowTitle = getString(Res.string.reminder_tomorrow_title),
            todayTitle = getString(Res.string.reminder_today_title),
            anniversaryCountdownTitle = getString(Res.string.reminder_anniversary_countdown_title),
            anniversaryTomorrowTitle = getString(Res.string.reminder_anniversary_tomorrow_title),
            anniversaryTodayTitle = getString(Res.string.reminder_anniversary_today_title),
            anniversaryBody = getString(Res.string.reminder_anniversary_body),
            occasionBody = getString(Res.string.reminder_occasion_body),
            eventBody = getString(Res.string.reminder_event_body),
        )
    }
}
