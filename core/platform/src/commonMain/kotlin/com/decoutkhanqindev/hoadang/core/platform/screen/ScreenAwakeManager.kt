package com.decoutkhanqindev.hoadang.core.platform.screen

interface ScreenAwakeManager {
    fun setKeepAwake(owner: String, isEnabled: Boolean)
}
