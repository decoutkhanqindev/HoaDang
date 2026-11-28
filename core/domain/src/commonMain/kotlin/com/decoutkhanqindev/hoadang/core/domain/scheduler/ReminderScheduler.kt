package com.decoutkhanqindev.hoadang.core.domain.scheduler

interface ReminderScheduler {
    suspend fun reschedule()
}
