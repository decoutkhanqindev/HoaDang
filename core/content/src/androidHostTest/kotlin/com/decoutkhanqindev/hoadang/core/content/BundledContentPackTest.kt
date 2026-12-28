package com.decoutkhanqindev.hoadang.core.content

import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BundledContentPackTest {
    private val contentDir = "src/commonMain/composeResources/files/content".toPath()

    @Test
    fun `bundled pack parses completely`() {
        val files = readBundledFiles()

        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Valid>(result)
    }

    @Test
    fun `bundled manifest matches every file`() {
        val files = readBundledFiles()

        val parseResult = ContentPackParser.parse(files)
        assertIs<ContentPackCheck.Valid>(parseResult)
        val pack = parseResult.pack

        val result = ContentPackParser.validateUpdate(files, pack)

        assertIs<ContentPackCheck.Valid>(result)
    }

    @Test
    fun `bundled references point to existing items`() {
        val files = readBundledFiles()
        val result = ContentPackParser.parse(files)
        assertIs<ContentPackCheck.Valid>(result)
        val pack = result.pack

        val prayerCategoryIds = pack.prayerCategories.map { it.id }.toSet()
        val sutraCategoryIds = pack.sutraCategories.map { it.id }.toSet()
        val prayerIds = pack.prayers.map { it.id }.toSet()

        for (prayer in pack.prayers) {
            assertTrue(
                prayerCategoryIds.contains(prayer.categoryId),
                "Prayer ${prayer.id} references unknown category ${prayer.categoryId}"
            )
        }

        for (sutra in pack.sutras) {
            assertTrue(
                sutraCategoryIds.contains(sutra.categoryId),
                "Sutra ${sutra.id} references unknown category ${sutra.categoryId}"
            )
        }

        for (occasion in pack.occasions) {
            assertTrue(occasion.prayerIds.isNotEmpty(), "Occasion ${occasion.id} has no prayer")
            for (prayerId in occasion.prayerIds) {
                assertTrue(
                    prayerIds.contains(prayerId),
                    "Occasion ${occasion.id} references unknown prayer $prayerId"
                )
            }
        }

        for ((key, prayerId) in pack.anniversaryRules.prayerIds) {
            assertTrue(
                prayerIds.contains(prayerId),
                "Anniversary rule prayerIds[$key] references unknown prayer $prayerId"
            )
        }

        for (year in pack.holidays.years) {
            for (holiday in year.holidays) {
                assertTrue(
                    holiday.from <= holiday.to,
                    "Holiday ${holiday.name} has from > to"
                )
            }
        }

        assertEquals(12, pack.almanac.goodHoursByDayChi.size, "goodHoursByDayChi should have 12 keys")
        val expectedChi = setOf("rat", "ox", "tiger", "cat", "dragon", "snake", "horse", "goat", "monkey", "rooster", "dog", "pig")
        assertEquals(expectedChi, pack.almanac.goodHoursByDayChi.keys, "goodHoursByDayChi should have all 12 chi")

        assertEquals(2, pack.almanac.version, "almanac version should be 2")
        assertEquals(12, pack.almanac.deities.size, "deities should have 12 items")
        assertEquals(6, pack.almanac.deities.count { it.isAuspicious }, "deities should have 6 auspicious")
        assertEquals(12, pack.almanac.firstDeityDayChiByMonthChi.size, "firstDeityDayChiByMonthChi should have 12 keys")
        assertEquals(12, pack.almanac.officers.size, "officers should have 12 items")
        assertTrue(pack.almanac.officers.all { it.goodFor.isNotEmpty() }, "each officer should have non-empty goodFor")
        assertEquals(28, pack.almanac.mansions.size, "mansions should have 28 items")
        assertEquals(14, pack.almanac.mansions.count { it.isGood }, "mansions should have 14 good")
        assertTrue(pack.almanac.mansionStartDate != null, "mansionStartDate should not be null")
        assertEquals(10, pack.almanac.clashingCansByDayCan.size, "clashingCansByDayCan should have 10 keys")
        assertTrue(pack.almanac.clashingCansByDayCan.values.all { it.size == 2 }, "each clashingCans entry should have 2 values")

        val prayerIdSet = pack.prayers.map { it.id }.toSet()
        assertEquals(pack.prayers.size, prayerIdSet.size, "Prayer IDs should be unique")

        val sutraIdSet = pack.sutras.map { it.id }.toSet()
        assertEquals(pack.sutras.size, sutraIdSet.size, "Sutra IDs should be unique")

        val occasionIdSet = pack.occasions.map { it.id }.toSet()
        assertEquals(pack.occasions.size, occasionIdSet.size, "Occasion IDs should be unique")

        val quoteIdSet = pack.quotes.map { it.id }.toSet()
        assertEquals(pack.quotes.size, quoteIdSet.size, "Quote IDs should be unique")
    }

    @Test
    fun `bundled yearly occasions follow the lunar year`() {
        val result = ContentPackParser.parse(readBundledFiles())
        assertIs<ContentPackCheck.Valid>(result)

        val yearly = result.pack.occasions
            .filter { it.category == "yearly" }
            .map { Triple(it.id, it.rule.month to it.rule.day, it.isReminderDefault) }

        assertEquals(
            listOf(
                Triple("tet", 1 to 1, true),
                Triple("nguyen_tieu", 1 to 15, true),
                Triple("han_thuc", 3 to 3, false),
                Triple("gio_to_hung_vuong", 3 to 10, true),
                Triple("thanh_minh", null to null, false),
                Triple("phat_dan", 4 to 15, true),
                Triple("doan_ngo", 5 to 5, false),
                Triple("vu_lan", 7 to 15, true),
                Triple("trung_thu", 8 to 15, true),
                Triple("ha_nguyen", 10 to 15, false),
                Triple("ong_tao", 12 to 23, true),
                Triple("giao_thua", 12 to 30, true),
            ),
            yearly
        )
    }

    @Test
    fun `bundled prayer bodies only use known placeholders`() {
        val files = readBundledFiles()
        val result = ContentPackParser.parse(files)
        assertIs<ContentPackCheck.Valid>(result)
        val pack = result.pack

        val knownPlaceholders = setOf(
            "lunar_date", "solar_date", "devotee_name",
            "devotee_address", "deceased_name", "deceased_relation"
        )
        val placeholderRegex = """\{\{([a-z_]+)\}\}""".toRegex()

        for (prayer in pack.prayers) {
            val foundPlaceholders = placeholderRegex.findAll(prayer.body).map { it.groupValues[1] }.toSet()
            val unknownPlaceholders = foundPlaceholders - knownPlaceholders
            assertTrue(
                unknownPlaceholders.isEmpty(),
                "Prayer ${prayer.id} uses unknown placeholders: $unknownPlaceholders"
            )
        }
    }

    private fun readBundledFiles(): Map<String, ByteArray> {
        val files = mutableMapOf<String, ByteArray>()
        val fileSystem = FileSystem.SYSTEM

        fileSystem.list(contentDir).forEach { path ->
            val name = path.name
            if (name.endsWith(".json")) {
                files[name] = fileSystem.read(path) { readByteArray() }
            }
        }

        return files
    }
}
