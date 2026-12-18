package com.decoutkhanqindev.hoadang.core.platform.screen

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet

class SystemBarsManager {
    private val darkOwners = MutableStateFlow(emptySet<String>())
    private val _isDarkBackground = MutableStateFlow(false)
    val isDarkBackground: StateFlow<Boolean> = _isDarkBackground.asStateFlow()

    fun setDarkBackground(owner: String, isDark: Boolean) {
        val owners = darkOwners.updateAndGet { if (isDark) it + owner else it - owner }
        _isDarkBackground.value = owners.isNotEmpty()
    }
}
