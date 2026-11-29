package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class MeditationPrefs(
    val durationMinutes: Int = 20,
    val startBellId: String = "bell_family",
    val isIntervalBellEnabled: Boolean = false,
    val intervalBellMinutes: Int = 5,
    val intervalBellId: String = "bell_small",
    val endBellId: String = "khanh",
    val isPrepareEnabled: Boolean = true,
    val activeSession: ActiveMeditation? = null,
    val isMindfulnessEnabled: Boolean = false,
    val mindfulnessIntervalMinutes: Int = 30,
    val windowStart: LocalTime = LocalTime(7, 0),
    val windowEnd: LocalTime = LocalTime(21, 0),
    val days: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val mindfulnessBellId: String = "bell_small",
    val skipUntil: LocalDate? = null
) {
    companion object {
        val DEFAULT = MeditationPrefs()
    }
}
