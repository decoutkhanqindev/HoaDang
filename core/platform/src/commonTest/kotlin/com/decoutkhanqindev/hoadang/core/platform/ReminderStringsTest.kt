package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationKind
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderChannel
import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderStrings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReminderStringsTest {
    private val strings = ReminderStrings(
        moonEveTitle = "Mai là %1\$s %2\$s, %3\$s",
        moonMorningTitle = "Hôm nay là %1\$s %2\$s",
        moonBody = "Chạm để mở văn khấn %1\$s.",
        countdownTitle = "Còn %1\$s ngày tới %2\$s",
        tomorrowTitle = "Mai là %1\$s",
        todayTitle = "Hôm nay là %1\$s",
        anniversaryCountdownTitle = "Còn %1\$s ngày tới giỗ %2\$s",
        anniversaryTomorrowTitle = "Mai là giỗ %1\$s",
        anniversaryTodayTitle = "Hôm nay là giỗ %1\$s",
        anniversaryBody = "%1\$s âm, %2\$s %3\$s. Chạm để xem sắm lễ.",
        occasionBody = "%1\$s, %2\$s %3\$s.",
        eventBody = "%1\$s %2\$s.",
    )
    private val zone = TimeZone.of("Asia/Ho_Chi_Minh")

    private fun planned(
        kind: NotificationKind,
        at: LocalDateTime,
        date: LocalDate,
        lunar: LunarDate,
        name: String?,
        daysBefore: Int,
        target: NotificationTarget,
    ) = PlannedNotification("id", at, kind, date, lunar, name, daysBefore, target)

    @Test
    fun `moon day eve reads like the sample and offers the sutra button`() {
        val target = NotificationTarget.Prayer("van_khan_mung1", LocalDate(2026, 12, 9))
        val content = strings.contentOf(
            planned(
                NotificationKind.MOON_DAY_EVE,
                LocalDateTime(2026, 12, 8, 18, 0),
                LocalDate(2026, 12, 9),
                LunarDate(1, 11, 2026, false),
                null,
                1,
                target,
            ),
            zone,
        )

        assertEquals("Mai là mùng 1 tháng 11, thứ Tư", content.title)
        assertEquals("Chạm để mở văn khấn mùng 1.", content.body)
        assertEquals(ReminderChannel.MOON_DAYS, content.channel)
        assertEquals(NotificationLink.Target(target), content.link)
        assertTrue(content.hasSutraAction)
        assertEquals(LocalDateTime(2026, 12, 8, 18, 0).toInstant(zone).toEpochMilliseconds(), content.atEpochMillis)
    }

    @Test
    fun `moon day morning names today`() {
        val content = strings.contentOf(
            planned(
                NotificationKind.MOON_DAY_MORNING,
                LocalDateTime(2026, 12, 23, 6, 0),
                LocalDate(2026, 12, 23),
                LunarDate(15, 11, 2026, false),
                null,
                0,
                NotificationTarget.Prayer("van_khan_ram", LocalDate(2026, 12, 23)),
            ),
            zone,
        )

        assertEquals("Hôm nay là rằm tháng 11", content.title)
        assertEquals("Chạm để mở văn khấn rằm.", content.body)
    }

    @Test
    fun `anniversary counts down then says tomorrow with the lunar date`() {
        val sevenDays = strings.contentOf(
            planned(
                NotificationKind.ANNIVERSARY,
                LocalDateTime(2026, 12, 9, 9, 0),
                LocalDate(2026, 12, 16),
                LunarDate(8, 11, 2026, false),
                "bà nội",
                7,
                NotificationTarget.Memorial(4),
            ),
            zone,
        )
        val evening = strings.contentOf(
            planned(
                NotificationKind.ANNIVERSARY_EVENING,
                LocalDateTime(2026, 12, 15, 18, 0),
                LocalDate(2026, 12, 16),
                LunarDate(8, 11, 2026, false),
                "bà nội",
                1,
                NotificationTarget.Memorial(4),
            ),
            zone,
        )

        assertEquals("Còn 7 ngày tới giỗ bà nội", sevenDays.title)
        assertEquals("8/11 âm, Thứ Tư 16/12. Chạm để xem sắm lễ.", sevenDays.body)
        assertEquals("Mai là giỗ bà nội", evening.title)
        assertEquals(ReminderChannel.ANNIVERSARIES, evening.channel)
        assertFalse(evening.hasSutraAction)
    }

    @Test
    fun `occasion shows the lunar and solar date`() {
        val content = strings.contentOf(
            planned(
                NotificationKind.OCCASION,
                LocalDateTime(2027, 1, 23, 9, 0),
                LocalDate(2027, 1, 30),
                LunarDate(23, 12, 2026, false),
                "Tết ông Công ông Táo",
                7,
                NotificationTarget.Festival("ong_tao"),
            ),
            zone,
        )

        assertEquals("Còn 7 ngày tới Tết ông Công ông Táo", content.title)
        assertEquals("23 tháng Chạp, Thứ Bảy 30/1/2027.", content.body)
        assertEquals(ReminderChannel.OCCASIONS, content.channel)
    }

    @Test
    fun `personal event the day before says tomorrow`() {
        val content = strings.contentOf(
            planned(
                NotificationKind.PERSONAL_EVENT,
                LocalDateTime(2026, 12, 15, 9, 0),
                LocalDate(2026, 12, 16),
                LunarDate(8, 11, 2026, false),
                "Sinh nhật mẹ",
                1,
                NotificationTarget.PersonalEvent(2),
            ),
            zone,
        )

        assertEquals("Mai là Sinh nhật mẹ", content.title)
        assertEquals("Thứ Tư 16/12/2026.", content.body)
    }
}
