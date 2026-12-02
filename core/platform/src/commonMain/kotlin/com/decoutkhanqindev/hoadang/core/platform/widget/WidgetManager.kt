package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

interface WidgetManager : WidgetUpdater {
    suspend fun writeSnapshot(snapshot: WidgetSnapshot)

    suspend fun installedTypes(): Set<String>
}
