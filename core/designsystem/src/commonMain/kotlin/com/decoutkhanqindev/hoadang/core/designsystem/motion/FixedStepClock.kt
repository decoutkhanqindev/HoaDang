package com.decoutkhanqindev.hoadang.core.designsystem.motion

internal class FixedStepClock {
    private var pendingSeconds = 0f

    fun consume(dtSeconds: Float): Int {
        pendingSeconds += dtSeconds.coerceIn(0f, MAX_FRAME_SECONDS)
        val steps = (pendingSeconds / STEP_SECONDS).toInt()
        pendingSeconds -= steps * STEP_SECONDS
        return steps
    }

    fun reset() {
        pendingSeconds = 0f
    }

    companion object {
        const val STEP_SECONDS = 1f / 240f
        const val MAX_FRAME_SECONDS = 1f / 30f
        const val FIRST_FRAME_SECONDS = 1f / 60f
    }
}
