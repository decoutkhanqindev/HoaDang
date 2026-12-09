package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import kotlin.time.Clock
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSJSONSerialization
import platform.Foundation.NSURL
import platform.Foundation.writeToURL

@OptIn(ExperimentalForeignApi::class)
class IosWidgetManager(
    private val buildSnapshot: suspend (LocalDate) -> Result<WidgetSnapshot>,
    private val launchTargetOf: (WidgetSnapshot, String, LocalDate) -> String,
    private val reloadAll: () -> Unit,
    private val currentKinds: suspend () -> Set<String>,
    private val fileUrl: () -> NSURL? = { widgetFileUrl() },
    private val clock: Clock = Clock.System,
) : WidgetManager, Tag {
    private val mutex = Mutex()

    override suspend fun refresh() {
        withContextCatching(
            Dispatchers.Default,
            block = {
                val result = buildSnapshot(today())
                result.onSuccess { writeSnapshot(it) }
                result.onFailure { throwable -> log(tag).e(throwable) { "Widget snapshot failed" } }
            },
            catch = { throwable -> log(tag).e(throwable) { "Widget refresh failed" } },
        )
    }

    override suspend fun writeSnapshot(snapshot: WidgetSnapshot) {
        withContextCatching(
            Dispatchers.Default,
            block = {
                mutex.withLock {
                    val url = fileUrl() ?: error("App Group container unavailable")
                    val data = NSJSONSerialization.dataWithJSONObject(buildWidgetJson(snapshot, launchTargetOf), 0uL, null)
                    if (data == null || !data.writeToURL(url, atomically = true)) error("Widget file not written")
                    reloadAll()
                }
            },
            catch = { throwable -> log(tag).e(throwable) { "Widget write failed" } },
        )
    }

    override suspend fun installedTypes(): Set<String> = withContextCatching(
        Dispatchers.Default,
        block = {
            val kinds = currentKinds()
            kinds.intersect(WidgetRender.TYPES.toSet())
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Read installed widgets failed" }
            emptySet()
        },
    )

    private fun today(): LocalDate = clock.todayIn(TimeZone.currentSystemDefault())

}

internal fun buildWidgetJson(
    snapshot: WidgetSnapshot,
    launchTargetOf: (WidgetSnapshot, String, LocalDate) -> String,
): Map<String, Any> {
    val styles = WidgetRender.TYPES.associateWith { snapshot.widgetStyle(it).toJson() }
    val entries = snapshot.widgetDates().map { date ->
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_SMALL, date)
        listOfNotNull(
            "date" to date.toString(),
            render.day?.let { "day" to it.toJson() },
            render.month?.let { "month" to it.toJson() },
            render.countdown?.let { "countdown" to it.toJson() },
            "styles" to styles,
            "launches" to WidgetRender.TYPES.associateWith { launchTargetOf(snapshot, it, date) },
        ).toMap()
    }
    return mapOf("version" to WIDGET_FILE_VERSION, "entries" to entries)
}

private fun WidgetRenderStyle.toJson(): Map<String, Any> = mapOf(
    "background" to background,
    "opacity" to opacity.toDouble(),
    "textColor" to textColor,
    "textScale" to textScale.toDouble(),
    "isEventLineVisible" to isEventLineVisible,
    "isQuoteLine" to isQuoteLine,
)

private fun WidgetDayRender.toJson(): Map<String, Any> = listOfNotNull(
    "weekday" to weekday,
    "solarDay" to solarDay,
    "month" to month,
    "year" to year,
    "lunarDate" to lunarDate,
    "lunarDayMonth" to lunarDayMonth,
    "yearCanChi" to yearCanChi,
    "dayCanChi" to dayCanChi,
    "goodHours" to goodHours,
    quote?.let { "quote" to it },
    eventLine?.let { "eventLine" to it },
).toMap()

private fun WidgetMonthRender.toJson(): Map<String, Any> = mapOf(
    "month" to month,
    "year" to year,
    "lunarMonths" to lunarMonths,
    "yearCanChi" to yearCanChi,
    "weeks" to weeks,
    "cells" to cells.map { cell ->
        mapOf(
            "solarDay" to cell.solarDay,
            "lunarDay" to cell.lunarDay,
            "isInMonth" to cell.isInMonth,
            "isToday" to cell.isToday,
            "isMoonDay" to cell.isMoonDay,
            "hasAnniversary" to cell.hasAnniversary,
        )
    },
)

private fun WidgetCountdownRender.toJson(): Map<String, Any> = listOfNotNull(
    "kind" to kind,
    "title" to title,
    "daysLeft" to daysLeft,
    lunarDate?.let { "lunarDate" to it },
    "solarDate" to solarDate,
).toMap()

@OptIn(ExperimentalForeignApi::class)
internal fun widgetFileUrl(): NSURL? {
    val fileManager = NSFileManager.defaultManager
    val appGroupUrl = fileManager.containerURLForSecurityApplicationGroupIdentifier(APP_GROUP_ID)
        ?: return null
    return appGroupUrl.URLByAppendingPathComponent(WIDGETS_FILE_NAME)
}

private const val WIDGET_FILE_VERSION = 1
private const val APP_GROUP_ID = "group.com.decoutkhanqindev.hoadang"
private const val WIDGETS_FILE_NAME = "widgets.json"
