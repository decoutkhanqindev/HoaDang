package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NotificationLinkTest {
    @Test
    fun `every link round trips through the intent extra`() {
        val links = listOf(
            NotificationLink.Sutras,
            NotificationLink.MindfulnessBell,
            NotificationLink.Target(NotificationTarget.Prayer("van_khan_mung1", LocalDate(2026, 12, 9))),
            NotificationLink.Target(NotificationTarget.Prayer(null, LocalDate(2026, 12, 23))),
            NotificationLink.Target(NotificationTarget.Festival("tet")),
            NotificationLink.Target(NotificationTarget.Memorial(12)),
            NotificationLink.Target(NotificationTarget.PersonalEvent(3)),
        )

        links.forEach { assertEquals(it, NotificationLink.decode(it.encode())) }
    }

    @Test
    fun `a broken extra decodes to no link`() {
        listOf("", "sutras|x", "prayer|a", "prayer|a|not-a-date", "festival|", "memorial|abc", "event", "other|1")
            .forEach { assertNull(NotificationLink.decode(it), it) }
    }
}
