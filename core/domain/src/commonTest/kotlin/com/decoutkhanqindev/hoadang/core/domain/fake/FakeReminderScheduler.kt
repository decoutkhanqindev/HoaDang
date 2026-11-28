package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0
        private set

    override suspend fun reschedule() {
        rescheduleCount++
    }

    fun reset() {
        rescheduleCount = 0
    }
}
