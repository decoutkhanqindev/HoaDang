package com.decoutkhanqindev.hoadang.shared

interface WidgetCenterBridge {
    fun reloadAllTimelines()
    fun currentKinds(completion: (List<String>) -> Unit)
}
