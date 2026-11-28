package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

sealed interface NotificationTarget {
    data class Prayer(val prayerId: String?, val date: LocalDate) : NotificationTarget

    data class Festival(val occasionId: String) : NotificationTarget

    data class Memorial(val deceasedId: Long) : NotificationTarget

    data class PersonalEvent(val eventId: Long) : NotificationTarget
}
