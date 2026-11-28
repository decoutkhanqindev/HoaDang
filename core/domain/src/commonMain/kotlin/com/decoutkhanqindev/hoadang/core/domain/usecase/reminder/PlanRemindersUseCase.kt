package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.bell.BellPlanner
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.reminder.ReminderPlanInput
import com.decoutkhanqindev.hoadang.core.domain.reminder.ReminderPlanner
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDateTime

class PlanRemindersUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val personalEventRepository: PersonalEventRepository,
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
    private val reminderSettingsRepository: ReminderSettingsRepository,
    private val mindfulnessSettingsRepository: MindfulnessSettingsRepository,
    private val limits: NotificationLimits,
) {
    suspend operator fun invoke(now: LocalDateTime): Result<List<PlannedNotification>> = suspendRunCatching {
        val bellMarkCount = if (limits.repeatingBellBudget != null) {
            BellPlanner.plan(now, mindfulnessSettingsRepository.mindfulnessSettings(), limits).dailyMarks.size
        } else {
            0
        }
        ReminderPlanner.plan(
            ReminderPlanInput(
                now = now,
                settings = reminderSettingsRepository.reminderSettings(),
                deceased = deceasedRepository.observeAll().first(),
                events = personalEventRepository.observeAll().first(),
                occasions = occasionRepository.occasions(),
                anniversaryRules = contentRepository.anniversaryRules(),
                limits = limits,
                bellMarkCount = bellMarkCount,
            ),
        )
    }
}
