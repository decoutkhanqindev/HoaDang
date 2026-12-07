package com.decoutkhanqindev.hoadang.shared.navigation

import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion

internal class ScreenMotion(val predictiveDurationMillis: Int) {
    var isPop: Boolean = false
        private set
    var isPredictive: Boolean = false
        private set
    var isDimmed: Boolean = false
        private set
    var fadeMillis: Int = AppMotion.DurationMillis.Calm
        private set

    fun onPush(isDimmed: Boolean, fadeMillis: Int = AppMotion.DurationMillis.Calm) {
        isPop = false
        isPredictive = false
        this.isDimmed = isDimmed
        this.fadeMillis = fadeMillis
    }

    fun onPop(isPredictive: Boolean, isDimmed: Boolean, fadeMillis: Int = AppMotion.DurationMillis.Calm) {
        isPop = true
        this.isPredictive = isPredictive
        this.isDimmed = isDimmed
        this.fadeMillis = fadeMillis
    }

    fun isDimmedScreen(isEntering: Boolean): Boolean = isDimmed && isEntering == isPop
}
