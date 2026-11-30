package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

interface ReminderManager : ReminderScheduler {
    suspend fun apply(plan: List<PlannedNotification>)

    suspend fun cancelAll()
}
