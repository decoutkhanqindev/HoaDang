package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class NotificationPrefs(
    val isMoonDaysEnabled: Boolean = true,
    val moonDayTime: LocalTime = LocalTime(18, 0),
    val isMoonDayMorningEnabled: Boolean = false,
    val isOccasionsEnabled: Boolean = true,
    val occasionEnabled: Map<String, Boolean> = emptyMap(),
    val occasionDaysBefore: List<Int> = listOf(7, 1),
    val occasionTime: LocalTime = LocalTime(9, 0),
    val isAnniversariesEnabled: Boolean = true
) {
    companion object {
        val DEFAULT = NotificationPrefs()
    }
}
