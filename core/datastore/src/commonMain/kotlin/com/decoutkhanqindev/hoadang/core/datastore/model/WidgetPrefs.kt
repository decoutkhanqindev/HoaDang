package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class WidgetPrefs(
    val styles: Map<String, WidgetStylePrefs> = emptyMap(),
    val wideMode: String = "hours",
    val countdownTarget: String = "auto"
) {
    companion object {
        val DEFAULT = WidgetPrefs()
    }
}
