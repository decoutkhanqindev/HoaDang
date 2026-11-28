package com.decoutkhanqindev.hoadang.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsTest {
    @Test
    fun `buildAnalyticsLine returns event name when no params`() {
        assertEquals("button_click", buildAnalyticsLine("button_click", emptyMap()))
    }

    @Test
    fun `buildAnalyticsLine formats single param correctly`() {
        assertEquals("date_convert direction=solar",
            buildAnalyticsLine("date_convert", mapOf("direction" to "solar")))
    }

    @Test
    fun `buildAnalyticsLine sorts params alphabetically`() {
        val params = mapOf(
            "z_param" to "z",
            "a_param" to "a",
            "m_param" to "m"
        )
        assertEquals("event_name a_param=a m_param=m z_param=z",
            buildAnalyticsLine("event_name", params))
    }

    @Test
    fun `buildAnalyticsLine handles null values`() {
        val params = mapOf<String, Any?>(
            "key" to null
        )
        assertEquals("event key=null", buildAnalyticsLine("event", params))
    }

    @Test
    fun `buildAnalyticsLine handles numeric values`() {
        val params = mapOf<String, Any?>(
            "count" to 42,
            "price" to 19.99
        )
        assertEquals("event count=42 price=19.99", buildAnalyticsLine("event", params))
    }

    @Test
    fun `LogAnalytics logs under the Analytics tag`() {
        assertEquals("Analytics", LogAnalytics().tag)
    }
}
