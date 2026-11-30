package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationKind

enum class ReminderChannel(val id: String) {
    MOON_DAYS("moon_days"),
    OCCASIONS("occasions"),
    ANNIVERSARIES("anniversaries");

    companion object {
        fun of(kind: NotificationKind): ReminderChannel = when (kind) {
            NotificationKind.MOON_DAY_EVE, NotificationKind.MOON_DAY_MORNING -> MOON_DAYS
            NotificationKind.OCCASION -> OCCASIONS
            NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING, NotificationKind.PERSONAL_EVENT ->
                ANNIVERSARIES
        }
    }
}
