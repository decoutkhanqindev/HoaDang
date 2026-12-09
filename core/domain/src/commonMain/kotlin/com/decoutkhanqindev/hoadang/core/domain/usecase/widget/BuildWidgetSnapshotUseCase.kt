package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.anniversaryTitle
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.anniversary.nextAnniversary
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetCountdown
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.occurrence.moonDayPrayerId
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.plus

class BuildWidgetSnapshotUseCase(
    private val calendarRepository: CalendarRepository,
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
    private val widgetSettingsRepository: WidgetSettingsRepository,
    private val observeDayItems: ObserveDayItemsUseCase,
    private val observeMonthGrid: ObserveMonthGridUseCase,
) {
    suspend operator fun invoke(today: LocalDate): Result<WidgetSnapshot> = suspendRunCatching {
        val settings = widgetSettingsRepository.widgetSettings()
        val days = (0 until DAY_COUNT).map { offset ->
            val date = today.plus(offset, DateTimeUnit.DAY)
            WidgetDay(
                day = calendarRepository.day(date),
                goodHours = calendarRepository.almanac(date).goodHours,
                items = observeDayItems(date).first(),
                quote = contentRepository.quote(date),
            )
        }
        val nextMonth = today.plus(1, DateTimeUnit.MONTH)
        val months = listOf(
            observeMonthGrid(today.year, today.month.number, today).first(),
            observeMonthGrid(nextMonth.year, nextMonth.month.number, today).first(),
        )
        WidgetSnapshot(today, days, months, countdown(today, settings.countdownTarget), settings)
    }

    private suspend fun countdown(today: LocalDate, target: String): WidgetCountdown? {
        val occasions = occasionRepository.occasions()
        return when {
            target == AUTO -> {
                val rules = contentRepository.anniversaryRules()
                val anniversaries = deceasedRepository.observeAll().first().mapNotNull { anniversaryCountdown(it, today, rules) }
                val festivals = occasions
                    .filter { it.rule !is OccasionDateRule.LunarMonthly }
                    .mapNotNull { occasionCountdown(it, today) }
                (anniversaries + festivals).minByOrNull { it.daysLeft }
            }
            target == MOON_DAY -> moonDayCountdown(today, occasions)
            target.startsWith(DECEASED_PREFIX) -> target.removePrefix(DECEASED_PREFIX).toLongOrNull()
                ?.let { deceasedRepository.get(it) }
                ?.let { anniversaryCountdown(it, today, contentRepository.anniversaryRules()) }
            target.startsWith(OCCASION_PREFIX) -> occasions
                .firstOrNull { it.id == target.removePrefix(OCCASION_PREFIX) }
                ?.let { occasionCountdown(it, today) }
            else -> null
        }
    }

    private fun anniversaryCountdown(deceased: Deceased, today: LocalDate, rules: AnniversaryRules): WidgetCountdown? {
        val anniversary = nextAnniversary(deceased, today, rules) ?: return null
        return WidgetCountdown(
            title = anniversaryTitle(deceased.callName),
            date = anniversary.nextDate,
            daysLeft = anniversary.daysLeft,
            target = NotificationTarget.Memorial(deceased.id),
        )
    }

    private fun occasionCountdown(occasion: Occasion, today: LocalDate): WidgetCountdown? =
        occasion.rule.datesBetween(today, today.plus(OCCASION_HORIZON_DAYS, DateTimeUnit.DAY)).firstOrNull()?.let {
            WidgetCountdown(occasion.name, it, today.daysUntil(it), NotificationTarget.Festival(occasion.id))
        }

    private fun moonDayCountdown(today: LocalDate, occasions: List<Occasion>): WidgetCountdown? =
        (0..MOON_SEARCH_DAYS)
            .map { today.plus(it, DateTimeUnit.DAY) }
            .firstOrNull { LunarCalendar.toLunar(it).day in MOON_DAYS }
            ?.let { date ->
                val lunar = LunarCalendar.toLunar(date)
                val prayerId = occasions.moonDayPrayerId(lunar.day)
                WidgetCountdown(
                    title = "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}",
                    date = date,
                    daysLeft = today.daysUntil(date),
                    target = NotificationTarget.Prayer(prayerId, date),
                )
            }

    companion object {
        private const val DAY_COUNT = 60
        private const val OCCASION_HORIZON_DAYS = 400
        private const val MOON_SEARCH_DAYS = 30
        const val AUTO = "auto"
        const val MOON_DAY = "moon_day"
        const val DECEASED_PREFIX = "deceased:"
        const val OCCASION_PREFIX = "occasion:"
        private val MOON_DAYS = setOf(1, 15)
    }
}
