package com.decoutkhanqindev.hoadang.core.content

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ContentPackParserTest {
    @Test
    fun `parse reads every file of a complete pack`() = runTest {
        val files = ContentFixtures.createPack()
        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Valid>(result)
        val pack = result.pack

        assertEquals(2, pack.prayerCategories.size)
        assertEquals(10, pack.prayers.size)
        assertEquals(2, pack.sutraCategories.size)
        assertEquals(4, pack.sutras.size)
        assertEquals(4, pack.occasions.size)
        assertEquals(1, pack.holidays.years.size)
        assertEquals(5, pack.quotes.size)
        assertEquals(12, pack.almanac.goodHoursByDayChi.size)
        assertEquals(1, pack.anniversaryRules.firstYear)

        val lunarYearlyOccasion = pack.occasions.find { it.id == "occasion_1" }
        assertEquals("lunar_yearly", lunarYearlyOccasion?.rule?.type)

        val lunarMonthlyOccasion = pack.occasions.find { it.id == "occasion_3" }
        assertEquals("lunar_monthly", lunarMonthlyOccasion?.rule?.type)
        assertEquals(3, lunarMonthlyOccasion?.rule?.day)

        val solarTermOccasion = pack.occasions.find { it.id == "occasion_2" }
        assertEquals("solar_term", solarTermOccasion?.rule?.type)
        assertEquals("thanh_minh", solarTermOccasion?.rule?.term)

        val occasionWithVegetarian = pack.occasions.find { it.id == "occasion_4" }
        assertTrue(occasionWithVegetarian?.vegetarianOfferings?.isNotEmpty() == true)

        val sutraWithNullRole = pack.sutras.find { it.id == "sutra_1" }
        val partWithoutRole = sutraWithNullRole?.parts?.find { it.title == "Phần 2" }
        assertEquals(null, partWithoutRole?.role)

        assertEquals(2027, pack.holidays.years[0].year)
        assertTrue(pack.holidays.years[0].holidays[0].isDayOff)

        assertEquals(12, pack.almanac.goodHoursByDayChi.size)
        assertTrue(pack.almanac.goodHoursByDayChi.containsKey("rat"))

        assertEquals("prayer_1", pack.anniversaryRules.prayerIds["first"])
        assertEquals("prayer_2", pack.anniversaryRules.prayerIds["final"])
        assertEquals("prayer_3", pack.anniversaryRules.prayerIds["regular"])
    }

    @Test
    fun `parse reports the first missing file`() = runTest {
        val files = ContentFixtures.createPack()
        val incompleteFiles = files.toMutableMap()
        incompleteFiles.remove("prayers.json")

        val result = ContentPackParser.parse(incompleteFiles)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.MissingFile>(result.problem)
        assertEquals("prayers.json", result.problem.name)
    }

    @Test
    fun `parse reports a file that is not valid JSON`() = runTest {
        val files = ContentFixtures.createPack().toMutableMap()
        files["prayers.json"] = "not valid json".encodeToByteArray()
        ContentFixtures.updateManifest(files)

        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.ParseFailed>(result.problem)
        assertEquals("prayers.json", result.problem.name)
    }

    @Test
    fun `parse rejects an unsupported schema version`() = runTest {
        val files = ContentFixtures.createPack(schemaVersion = 2)

        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.UnsupportedSchema>(result.problem)
        assertEquals(2, result.problem.schemaVersion)
    }

    @Test
    fun `update with a wrong SHA-256 is rejected`() = runTest {
        val currentFiles = ContentFixtures.createPack()
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack()
        val corruptedFiles = updateFiles.toMutableMap()
        corruptedFiles["prayers.json"] = """[{"id":"p1","code":"VK01"}]""".encodeToByteArray()

        val result = ContentPackParser.validateUpdate(corruptedFiles, currentPack)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.ShaMismatch>(result.problem)
        assertEquals("prayers.json", result.problem.name)
    }

    @Test
    fun `update missing a file is rejected`() = runTest {
        val currentFiles = ContentFixtures.createPack()
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack().toMutableMap()
        updateFiles.remove("sutras.json")
        ContentFixtures.updateManifest(updateFiles)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.MissingFile>(result.problem)
        assertEquals("sutras.json", result.problem.name)
    }

    @Test
    fun `update that drops half of the prayers is rejected`() = runTest {
        val currentFiles = ContentFixtures.createPack(prayers = 10)
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack(prayers = 5)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.CountDropped>(result.problem)
        assertEquals("prayers.json", result.problem.name)
        assertEquals(10, result.problem.before)
        assertEquals(5, result.problem.after)
    }

    @Test
    fun `update that drops exactly ten percent is accepted`() = runTest {
        val currentFiles = ContentFixtures.createPack(prayers = 10)
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack(prayers = 9)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Valid>(result)
    }

    @Test
    fun `update with broken JSON but a matching SHA-256 is rejected`() = runTest {
        val currentFiles = ContentFixtures.createPack()
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack().toMutableMap()
        updateFiles["prayers.json"] = "not valid json".encodeToByteArray()
        ContentFixtures.updateManifest(updateFiles)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.ParseFailed>(result.problem)
        assertEquals("prayers.json", result.problem.name)
    }

    @Test
    fun `update with a newer schema version is rejected`() = runTest {
        val currentFiles = ContentFixtures.createPack(schemaVersion = 1)
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack(schemaVersion = 2)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Invalid>(result)
        assertIs<ContentPackProblem.UnsupportedSchema>(result.problem)
        assertEquals(2, result.problem.schemaVersion)
    }

    @Test
    fun `valid update is accepted`() = runTest {
        val currentFiles = ContentFixtures.createPack(packVersion = 1)
        val currentResult = ContentPackParser.parse(currentFiles)
        assertIs<ContentPackCheck.Valid>(currentResult)
        val currentPack = currentResult.pack

        val updateFiles = ContentFixtures.createPack(packVersion = 2)

        val result = ContentPackParser.validateUpdate(updateFiles, currentPack)

        assertIs<ContentPackCheck.Valid>(result)
        assertEquals(2, result.pack.manifest.packVersion)
    }

    @Test
    fun `a pack without phrases is valid with no phrases`() = runTest {
        val result = ContentPackParser.parse(ContentFixtures.createPack())

        assertIs<ContentPackCheck.Valid>(result)
        assertTrue(result.pack.phrases.isEmpty())
    }

    @Test
    fun `phrases are read when the pack has them`() = runTest {
        val files = ContentFixtures.createPack().toMutableMap()
        files["phrases.json"] = """[{"id":"p1","text":"Câu một"},{"id":"p2","text":"Câu hai","note":"Ghi chú"}]""".encodeToByteArray()
        ContentFixtures.updateManifest(files)

        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Valid>(result)
        assertEquals(listOf("p1", "p2"), result.pack.phrases.map { it.id })
        assertEquals("Ghi chú", result.pack.phrases.last().note)
    }

    @Test
    fun `broken phrases make the pack invalid`() = runTest {
        val files = ContentFixtures.createPack().toMutableMap()
        files["phrases.json"] = "not valid json".encodeToByteArray()
        ContentFixtures.updateManifest(files)

        val result = ContentPackParser.parse(files)

        assertIs<ContentPackCheck.Invalid>(result)
        assertEquals("phrases.json", (result.problem as ContentPackProblem.ParseFailed).name)
    }
}
