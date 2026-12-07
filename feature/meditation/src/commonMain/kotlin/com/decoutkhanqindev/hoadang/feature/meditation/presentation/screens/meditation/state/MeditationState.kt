package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state

data class MeditationState(
    val isLoading: Boolean = true,
    val plannedSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val intervalMinutes: Int? = null,
    val isPaused: Boolean = false,
    val isTimeUp: Boolean = false,
    val showEndConfirm: Boolean = false,
) {
    val plannedMinutes: Int get() = plannedSeconds / SECONDS_PER_MINUTE

    val burnedFraction: Float get() = if (plannedSeconds == 0) 0f else elapsedSeconds.toFloat() / plannedSeconds

    companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}
