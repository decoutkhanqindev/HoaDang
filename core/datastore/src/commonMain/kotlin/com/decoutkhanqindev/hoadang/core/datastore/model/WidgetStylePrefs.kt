package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class WidgetStylePrefs(
    val background: String = "glass",
    val opacity: Float = 0.6f,
    val textColor: String = "system",
    val textSize: String = "large",
    val isEventLineVisible: Boolean = true
) {
    companion object {
        val DEFAULT = WidgetStylePrefs()
    }
}
