package com.decoutkhanqindev.hoadang.core.platform.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

class AndroidWidgetManager(
    private val context: Context,
    private val buildSnapshot: suspend (LocalDate) -> Result<WidgetSnapshot>,
    private val clock: Clock = Clock.System,
) : WidgetManager, Tag {
    private val appWidgetManager = AppWidgetManager.getInstance(context)
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val latest = MutableStateFlow<WidgetSnapshot?>(null)
    val snapshots: StateFlow<WidgetSnapshot?> = latest.asStateFlow()
    private val mutex = Mutex()

    override suspend fun refresh() = withContextCatching(
        Dispatchers.Default,
        block = {
            mutex.withLock {
                if (placedWidgets().isEmpty()) {
                    latest.value = null
                    cancelMidnightUpdate()
                } else {
                    scheduleMidnightUpdate()
                    buildSnapshot(today())
                        .onSuccess(::store)
                        .onFailure { throwable -> log(tag).e(throwable) { "Widget snapshot failed" } }
                }
            }
            Unit
        },
        catch = { throwable -> log(tag).e(throwable) { "Widget refresh failed" } },
    )

    override suspend fun writeSnapshot(snapshot: WidgetSnapshot) = withContextCatching(
        Dispatchers.Default,
        block = { mutex.withLock { store(snapshot) } },
        catch = { throwable -> log(tag).e(throwable) { "Widget redraw failed" } },
    )

    override suspend fun installedTypes(): Set<String> = withContextCatching(
        Dispatchers.Default,
        block = { placedWidgets().mapNotNullTo(mutableSetOf()) { (provider, _) -> typeOf(provider) } },
        catch = { throwable ->
            log(tag).w(throwable) { "Read installed widgets failed" }
            emptySet()
        },
    )

    suspend fun snapshot(): WidgetSnapshot? = withContextCatching(
        Dispatchers.Default,
        block = {
            val today = today()
            latest.value?.takeIf { it.today == today }
                ?: buildSnapshot(today).getOrNull()?.also { latest.value = it }
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Widget snapshot read failed" }
            null
        },
    )

    private fun store(snapshot: WidgetSnapshot) {
        latest.value = snapshot
        placedWidgets().forEach { (provider, ids) ->
            context.sendBroadcast(
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .setComponent(provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
            )
        }
    }

    private fun placedWidgets(): List<Pair<ComponentName, IntArray>> =
        appWidgetManager.getInstalledProvidersForPackage(context.packageName, null)
            .map { it.provider to appWidgetManager.getAppWidgetIds(it.provider) }
            .filter { (_, ids) -> ids.isNotEmpty() }

    @Suppress("DEPRECATION")
    private fun typeOf(provider: ComponentName): String? = try {
        context.packageManager.getReceiverInfo(provider, PackageManager.GET_META_DATA).metaData?.getString(META_WIDGET_TYPE)
    } catch (e: PackageManager.NameNotFoundException) {
        log(tag).w(e) { "Widget receiver $provider not found" }
        null
    }

    private fun today(): LocalDate = clock.todayIn(TimeZone.currentSystemDefault())

    private fun scheduleMidnightUpdate() {
        val timeZone = TimeZone.currentSystemDefault()
        val nextMidnight = today().plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone).toEpochMilliseconds() + MIDNIGHT_DELAY_MILLIS
        alarmManager?.setAndAllowWhileIdle(AlarmManager.RTC, nextMidnight, midnightIntent())
    }

    private fun cancelMidnightUpdate() {
        alarmManager?.cancel(midnightIntent())
    }

    private fun midnightIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(ACTION_WIDGET_MIDNIGHT).setPackage(context.packageName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    companion object {
        const val META_WIDGET_TYPE = "com.decoutkhanqindev.hoadang.widget_type"
        const val ACTION_WIDGET_MIDNIGHT = "com.decoutkhanqindev.hoadang.action.WIDGET_MIDNIGHT"
        private const val MIDNIGHT_DELAY_MILLIS = 60_000L
    }
}
