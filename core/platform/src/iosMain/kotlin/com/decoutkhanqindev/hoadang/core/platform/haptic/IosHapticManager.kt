package com.decoutkhanqindev.hoadang.core.platform.haptic

import com.decoutkhanqindev.hoadang.core.common.HapticToken
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType

class IosHapticManager : HapticManager {
    override fun perform(token: HapticToken) {
        when (token) {
            HapticToken.TICK, HapticToken.TOGGLE -> impact(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
            HapticToken.THRESHOLD -> impact(UIImpactFeedbackStyle.UIImpactFeedbackStyleSoft)
            HapticToken.CONFIRM -> notify(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
            HapticToken.REJECT -> notify(UINotificationFeedbackType.UINotificationFeedbackTypeError)
        }
    }

    private fun impact(style: UIImpactFeedbackStyle) {
        UIImpactFeedbackGenerator(style).impactOccurred()
    }

    private fun notify(type: UINotificationFeedbackType) {
        UINotificationFeedbackGenerator().notificationOccurred(type)
    }
}
