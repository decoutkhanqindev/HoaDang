package com.decoutkhanqindev.hoadang.shared.navigation

internal class ScreenMotion(val predictiveDurationMillis: Int) {
    var isPop: Boolean = false
        private set
    var isPredictive: Boolean = false
        private set
    var isDimmed: Boolean = false
        private set

    fun onPush(isDimmed: Boolean) {
        isPop = false
        isPredictive = false
        this.isDimmed = isDimmed
    }

    fun onPop(isPredictive: Boolean, isDimmed: Boolean) {
        isPop = true
        this.isPredictive = isPredictive
        this.isDimmed = isDimmed
    }

    fun isDimmedScreen(isEntering: Boolean): Boolean = isDimmed && isEntering == isPop
}
