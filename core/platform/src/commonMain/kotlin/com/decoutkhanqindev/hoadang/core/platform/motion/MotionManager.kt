package com.decoutkhanqindev.hoadang.core.platform.motion

import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import kotlinx.coroutines.flow.StateFlow

interface MotionManager {
    val level: StateFlow<MotionLevel>
}
