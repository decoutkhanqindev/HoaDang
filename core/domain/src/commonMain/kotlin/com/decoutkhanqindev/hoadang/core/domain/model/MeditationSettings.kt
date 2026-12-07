package com.decoutkhanqindev.hoadang.core.domain.model

data class MeditationSettings(
    val durationMinutes: Int,
    val startBellId: String,
    val isIntervalEnabled: Boolean,
    val intervalMinutes: Int,
    val intervalBellId: String,
    val endBellId: String,
    val isPrepareEnabled: Boolean,
) {
    companion object {
        const val PREPARE_SECONDS = 10
    }
}
