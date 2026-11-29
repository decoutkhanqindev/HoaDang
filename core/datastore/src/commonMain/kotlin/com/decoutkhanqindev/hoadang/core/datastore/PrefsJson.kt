package com.decoutkhanqindev.hoadang.core.datastore

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal val prefsJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
    encodeDefaults = true
}

internal fun <T> Json.decodeOrNull(serializer: KSerializer<T>, raw: String): T? = try {
    decodeFromString(serializer, raw)
} catch (e: SerializationException) {
    null
}
