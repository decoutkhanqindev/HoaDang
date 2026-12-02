package com.decoutkhanqindev.hoadang.core.platform.bell

import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant

interface BellManager : BellScheduler {
    val canScheduleExact: StateFlow<Boolean>

    suspend fun apply(plan: BellPlan)

    suspend fun scheduleSessionBells(
        endAt: Instant,
        durationMinutes: Int,
        intervalMinutes: Int?,
        intervalBellId: String,
        endBellId: String,
    )

    suspend fun cancelSessionBells()

    fun setSessionScreenVisible(isVisible: Boolean)
}
