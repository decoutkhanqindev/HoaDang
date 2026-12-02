package com.decoutkhanqindev.hoadang.shared

import android.app.Application
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.platform.widget.AndroidWidgetManager
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@RunWith(AndroidJUnit4::class)
class WidgetManagerHostTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val clock = object : Clock {
        override fun now(): Instant = Instant.parse("2026-12-02T05:00:00Z")
    }
    private val today = clock.todayIn(TimeZone.currentSystemDefault())
    private var builds = 0

    private fun snapshotOf(day: LocalDate) = WidgetSnapshot(
        today = day,
        days = emptyList(),
        months = emptyList(),
        countdown = null,
        settings = WidgetSettings(styles = emptyMap(), wideMode = "day", countdownTarget = "next"),
    )

    private val manager = AndroidWidgetManager(
        context = context,
        buildSnapshot = { day ->
            builds++
            Result.success(snapshotOf(day))
        },
        clock = clock,
    )

    private fun redraws() = shadowOf(context).broadcastIntents.filter { it.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE }

    @Test
    fun `without a placed widget refresh builds and sends nothing`() = runTest {
        manager.refresh()

        assertEquals(0, builds)
        assertEquals(emptySet(), manager.installedTypes())
        assertTrue(redraws().isEmpty())
    }

    @Test
    fun `a placed widget gets a fresh snapshot and a redraw`() = runTest {
        val provider = ComponentName(context, "com.decoutkhanqindev.hoadang.FakeWidgetReceiver")
        val info = AppWidgetProviderInfo().apply { this.provider = provider }
        shadowOf(AppWidgetManager.getInstance(context)).apply {
            addInstalledProvidersForProfile(null, info)
            addBoundWidget(42, info)
        }

        manager.refresh()

        assertEquals(1, builds)
        val redraw = redraws().single()
        assertEquals(provider, redraw.component)
        assertContentEquals(intArrayOf(42), redraw.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS))
        assertEquals(today, manager.snapshot()?.today)
        assertEquals(1, builds)
    }
}
