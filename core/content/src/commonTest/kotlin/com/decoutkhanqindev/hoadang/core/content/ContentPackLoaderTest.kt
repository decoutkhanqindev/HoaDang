package com.decoutkhanqindev.hoadang.core.content

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ContentPackLoaderTest {
    @Test
    fun `without a downloaded pack the bundled pack is used`() = runTest {
        val bundledFiles = ContentFixtures.createPack()
        val bundled = FakeContentFiles(bundledFiles)
        val loader = ContentPackLoader(bundled = bundled, downloaded = null)

        val pack = loader.pack()

        assertEquals(2, pack.manifest.packVersion)
        assertFalse(loader.hasUpdateSource)
    }

    @Test
    fun `a valid newer downloaded pack replaces the bundled pack`() = runTest {
        val bundledFiles = ContentFixtures.createPack(packVersion = 1)
        val bundled = FakeContentFiles(bundledFiles)
        val downloadedFiles = ContentFixtures.createPack(packVersion = 2)
        val downloaded = FakeContentFiles(downloadedFiles)

        val loader = ContentPackLoader(bundled = bundled, downloaded = downloaded)

        val pack = loader.pack()

        assertEquals(2, pack.manifest.packVersion)
        assertTrue(loader.hasUpdateSource)
    }

    @Test
    fun `an invalid downloaded pack falls back to the bundled pack`() = runTest {
        val bundledFiles = ContentFixtures.createPack(packVersion = 1)
        val bundled = FakeContentFiles(bundledFiles)
        val downloadedFiles = ContentFixtures.createPack(packVersion = 2).toMutableMap()
        downloadedFiles.remove("prayers.json")
        ContentFixtures.updateManifest(downloadedFiles)
        val downloaded = FakeContentFiles(downloadedFiles)

        val loader = ContentPackLoader(bundled = bundled, downloaded = downloaded)

        val pack = loader.pack()

        assertEquals(1, pack.manifest.packVersion)
    }

    @Test
    fun `a downloaded pack that is not newer is ignored`() = runTest {
        val bundledFiles = ContentFixtures.createPack(packVersion = 2)
        val bundled = FakeContentFiles(bundledFiles)
        val downloadedFiles = ContentFixtures.createPack(packVersion = 1)
        val downloaded = FakeContentFiles(downloadedFiles)

        val loader = ContentPackLoader(bundled = bundled, downloaded = downloaded)

        val pack = loader.pack()

        assertEquals(2, pack.manifest.packVersion)
    }

    @Test
    fun `pack is read once and cached`() = runTest {
        val bundledFiles = ContentFixtures.createPack()
        val bundled = FakeContentFiles(bundledFiles)
        val loader = ContentPackLoader(bundled = bundled, downloaded = null)

        loader.pack()
        val firstReadCount = bundled.readCount

        loader.pack()
        val secondReadCount = bundled.readCount

        assertEquals(firstReadCount, secondReadCount)
    }

    @Test
    fun `checkForUpdate reports no new pack`() = runTest {
        val bundledFiles = ContentFixtures.createPack()
        val bundled = FakeContentFiles(bundledFiles)
        val loader = ContentPackLoader(bundled = bundled, downloaded = null)

        val hasUpdate = loader.checkForUpdate()

        assertFalse(hasUpdate)
    }
}
