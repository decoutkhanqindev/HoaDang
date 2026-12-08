package com.decoutkhanqindev.hoadang.core.platform.screen

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import platform.UIKit.UIApplication

class IosScreenAwakeManager : ScreenAwakeManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val owners = MutableStateFlow(emptySet<String>())

    override fun setKeepAwake(owner: String, isEnabled: Boolean) {
        owners.update { if (isEnabled) it + owner else it - owner }
        scope.launch { UIApplication.sharedApplication.idleTimerDisabled = owners.value.isNotEmpty() }
    }
}
