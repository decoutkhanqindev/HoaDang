package com.decoutkhanqindev.hoadang.core.platform.haptic

import android.os.Build
import android.view.HapticFeedbackConstants
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge

class AndroidHapticManager(private val bridge: AndroidActivityBridge) : HapticManager {
    override fun perform(token: HapticToken) {
        bridge.view?.performHapticFeedback(feedbackOf(token))
    }

    private fun feedbackOf(token: HapticToken): Int {
        val isApi34 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
        return when (token) {
            HapticToken.TICK -> HapticFeedbackConstants.CLOCK_TICK
            HapticToken.TOGGLE -> if (isApi34) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.CLOCK_TICK
            HapticToken.CONFIRM -> HapticFeedbackConstants.CONFIRM
            HapticToken.REJECT -> HapticFeedbackConstants.REJECT
            HapticToken.THRESHOLD ->
                if (isApi34) HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE else HapticFeedbackConstants.CLOCK_TICK
        }
    }
}
