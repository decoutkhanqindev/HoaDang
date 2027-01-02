package com.decoutkhanqindev.hoadang.core.common

interface Analytics {
    val isRemote: Boolean get() = false

    fun track(event: String, params: Map<String, Any?> = emptyMap())
}

internal fun buildAnalyticsLine(event: String, params: Map<String, Any?>): String =
    (listOf(event) + params.entries.sortedBy { it.key }.map { (key, value) -> "$key=$value" }).joinToString(" ")

class LogAnalytics(private val isEnabled: () -> Boolean = { true }) : Analytics, Tag {
    override val tag: String = "Analytics"

    override fun track(event: String, params: Map<String, Any?>) {
        if (!isEnabled()) return
        log(tag).d { buildAnalyticsLine(event, params) }
    }
}
