package com.decoutkhanqindev.hoadang.core.domain.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import kotlinx.datetime.LocalDateTime

data class ReminderPlanInput(
    val now: LocalDateTime,
    val settings: ReminderSettings,
    val deceased: List<Deceased>,
    val events: List<PersonalEvent>,
    val occasions: List<Occasion>,
    val anniversaryRules: AnniversaryRules,
    val limits: NotificationLimits,
    val bellMarkCount: Int,
)
