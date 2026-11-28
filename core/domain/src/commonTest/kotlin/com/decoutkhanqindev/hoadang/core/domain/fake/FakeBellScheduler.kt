package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler

class FakeBellScheduler : BellScheduler {
    var rescheduleCount = 0
        private set

    override suspend fun reschedule() {
        rescheduleCount++
    }
}
