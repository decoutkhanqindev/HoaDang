package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class FakeWidgetUpdater : WidgetUpdater {
    var refreshCount = 0
        private set

    override suspend fun refresh() {
        refreshCount++
    }

    fun reset() {
        refreshCount = 0
    }
}
