package com.decoutkhanqindev.hoadang.core.common

interface Analytics {
    fun track(event: String, params: Map<String, Any?> = emptyMap())
}

internal fun buildAnalyticsLine(event: String, params: Map<String, Any?>): String =
    (listOf(event) + params.entries.sortedBy { it.key }.map { (key, value) -> "$key=$value" }).joinToString(" ")

class LogAnalytics : Analytics, Tag {
    override val tag: String = "Analytics"

    override fun track(event: String, params: Map<String, Any?>) {
        log(tag).d { buildAnalyticsLine(event, params) }
    }
}
