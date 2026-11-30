package com.decoutkhanqindev.hoadang.core.navigation

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class LaunchTarget(val tab: MainTabValue, val destination: AppDestination?) {
    fun encode(): String = json.encodeToString(serializer(), this)

    companion object {
        const val EXTRA_KEY = "launch_target"

        private val json = Json { ignoreUnknownKeys = true }

        fun decode(raw: String): LaunchTarget? = try {
            json.decodeFromString(serializer(), raw)
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}
