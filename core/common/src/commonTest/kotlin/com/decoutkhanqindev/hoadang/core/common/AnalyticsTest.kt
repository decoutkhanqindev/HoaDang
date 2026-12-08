package com.decoutkhanqindev.hoadang.core.common

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.platformLogWriter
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

    @Test
    fun `LogAnalytics drops events while disabled and logs them again once enabled`() {
        val lines = mutableListOf<String>()
        var isEnabled = false
        Logger.setLogWriters(
            object : LogWriter() {
                override fun log(severity: Severity, message: String, tag: String, throwable: Throwable?) {
                    if (tag == "Analytics") lines += message
                }
            },
        )
        try {
            val analytics = LogAnalytics(isEnabled = { isEnabled })

            analytics.track("day_view", emptyMap())
            assertEquals(emptyList(), lines)

            isEnabled = true
            analytics.track("day_view", emptyMap())
            assertEquals(listOf("day_view"), lines)
        } finally {
            Logger.setLogWriters(platformLogWriter())
        }
    }
}
