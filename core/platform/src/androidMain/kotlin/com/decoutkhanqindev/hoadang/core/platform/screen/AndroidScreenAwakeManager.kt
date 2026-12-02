package com.decoutkhanqindev.hoadang.core.platform.screen

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AndroidScreenAwakeManager(private val bridge: AndroidActivityBridge) : ScreenAwakeManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val owners = MutableStateFlow(emptySet<String>())

    init {
        scope.launch {
            bridge.resumes.collectCatching(
                block = { applyToView() },
                catch = { throwable -> log(tag).e(throwable) { "Keep awake refresh failed" } },
            )
        }
    }

    override fun setKeepAwake(owner: String, isEnabled: Boolean) {
        owners.update { if (isEnabled) it + owner else it - owner }
        scope.launch { applyToView() }
    }

    private fun applyToView() {
        bridge.view?.keepScreenOn = owners.value.isNotEmpty()
    }
}
