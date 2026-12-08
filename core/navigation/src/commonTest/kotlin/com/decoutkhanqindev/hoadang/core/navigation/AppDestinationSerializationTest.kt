package com.decoutkhanqindev.hoadang.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppDestinationSerializationTest {
    private val module = appSavedStateConfiguration.serializersModule
    private val json = Json { serializersModule = module }
    private val navKeySerializer = PolymorphicSerializer(NavKey::class)

    @Test
    fun `every AppDestination subclass is registered as NavKey`() {
        val names = AppDestination.serializer().descriptor.getElementDescriptor(1).elementNames.toList()
        val missing = names.filter { module.getPolymorphic(NavKey::class, it) == null }
        assertEquals(47, names.size)
        assertTrue(missing.isEmpty(), "missing: $missing")
    }

    @Test
    fun `destinations round-trip as NavKey`() {
        val destinations = listOf(
            AppDestination.SplashDestination,
            AppDestination.WelcomeStepDestination,
            AppDestination.WidgetStepDestination,
            AppDestination.TodayDestination,
            AppDestination.MainDestination(),
            AppDestination.MainDestination("MEMORIALS"),
            AppDestination.DayDetailDestination("2026-12-08"),
            AppDestination.DeceasedFormDestination(),
            AppDestination.DeceasedFormDestination(123L, 15, 10, 2024, true),
            AppDestination.PrayerDestination("prayer-001", "2026-12-08", 456L, "memorial"),
            AppDestination.MeditationDoneDestination(30),
        )
        destinations.forEach { destination ->
            val encoded = json.encodeToString(navKeySerializer, destination)
            assertEquals(destination, json.decodeFromString(navKeySerializer, encoded))
        }
    }
}
