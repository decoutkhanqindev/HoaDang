package com.decoutkhanqindev.hoadang.core.data.mapper

import kotlinx.datetime.LocalTime

internal fun Enum<*>.toStoredId(): String = name.lowercase()

internal inline fun <reified E : Enum<E>> String.toEnumOrNull(): E? =
    enumValues<E>().firstOrNull { it.name.equals(this, ignoreCase = true) }

internal fun LocalTime.toMinuteOfDay(): Int = hour * 60 + minute

internal fun Int.toLocalTime(): LocalTime = LocalTime(this / 60 % 24, this % 60)
