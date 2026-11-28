package com.decoutkhanqindev.hoadang.core.domain.scheduler

interface BellScheduler {
    suspend fun reschedule()
}
