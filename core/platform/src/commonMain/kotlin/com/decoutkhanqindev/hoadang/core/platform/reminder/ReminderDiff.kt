package com.decoutkhanqindev.hoadang.core.platform.reminder

data class ReminderDiff(val toSchedule: Set<String>, val toCancel: Set<String>) {
    companion object {
        fun of(scheduled: Map<String, String>, planned: Map<String, String>): ReminderDiff = ReminderDiff(
            toSchedule = planned.filter { (id, fingerprint) -> scheduled[id] != fingerprint }.keys,
            toCancel = scheduled.keys - planned.keys,
        )
    }
}
