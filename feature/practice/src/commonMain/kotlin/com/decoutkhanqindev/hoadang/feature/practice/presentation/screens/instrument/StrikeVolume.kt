package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument

import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import kotlin.time.TimeMark
import kotlin.time.TimeSource

fun strikeVolume(previousVolume: Float, sinceLastStrikeMs: Long?): Float =
    if (sinceLastStrikeMs != null && sinceLastStrikeMs < StrikeVolume.FAST_STRIKE_MILLIS) {
        (previousVolume * StrikeVolume.FAST_STRIKE_FACTOR).coerceAtLeast(StrikeVolume.MIN_FACTOR)
    } else {
        1f
    }

object StrikeVolume {
    const val FAST_STRIKE_MILLIS = 120L
    const val FAST_STRIKE_FACTOR = 0.94f
    const val MIN_FACTOR = 0.7f
}

internal class StrikePlayer(private val soundManager: SoundManager) {
    private var lastStrike: TimeMark? = null
    private var lastFactor = 1f

    fun play(state: InstrumentState) {
        val since = lastStrike?.elapsedNow()?.inWholeMilliseconds
        lastStrike = TimeSource.Monotonic.markNow()
        lastFactor = strikeVolume(lastFactor, since)
        if (!state.sound.isMuted) soundManager.play(state.soundId, state.sound.volume * lastFactor)
    }
}
