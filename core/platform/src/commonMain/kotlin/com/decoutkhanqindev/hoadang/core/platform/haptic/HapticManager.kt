package com.decoutkhanqindev.hoadang.core.platform.haptic

import com.decoutkhanqindev.hoadang.core.common.HapticToken

interface HapticManager {
    fun perform(token: HapticToken)
}
