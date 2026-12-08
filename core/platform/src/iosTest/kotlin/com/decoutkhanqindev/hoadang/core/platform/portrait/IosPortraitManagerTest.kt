package com.decoutkhanqindev.hoadang.core.platform.portrait

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.test.runTest
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.writeToURL
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalForeignApi::class)
class IosPortraitManagerTest {
    private lateinit var tempDir: NSURL
    private lateinit var manager: IosPortraitManager

    @BeforeTest
    fun setup() {
        tempDir = NSURL.fileURLWithPath(NSTemporaryDirectory()).URLByAppendingPathComponent("portrait-test-${NSUUID().UUIDString}")!!
        NSFileManager.defaultManager.createDirectoryAtURL(tempDir, withIntermediateDirectories = true, attributes = null, error = null)
        manager = IosPortraitManager(tempDir.path!!)
    }

    @AfterTest
    fun tearDown() {
        NSFileManager.defaultManager.removeItemAtURL(tempDir, null)
    }

    @Test
    fun `loadForCrop returns image with max edge 1600`() = runTest {
        val sourcePath = createTestImage(3000, 2000)
        val bitmap = manager.loadForCrop(sourcePath)
        assertTrue(bitmap != null)
        val longerEdge = maxOf(bitmap.width, bitmap.height)
        assertTrue(longerEdge <= 1600)
    }

    @Test
    fun `saveCropped produces 960x1200 JPEG`() = runTest {
        val sourcePath = createTestImage(3000, 2000)
        val crop = CropSpec(rotationQuarterTurns = 1, scale = 1f, offsetX = 0f, offsetY = 0f)
        val croppedPath = manager.saveCropped(sourcePath, crop)
        assertTrue(croppedPath != null)
        assertTrue(croppedPath.startsWith("portraits/tmp/"))
        assertTrue(croppedPath.endsWith(".jpg"))
        val bitmap = manager.load(croppedPath, 1200)
        assertTrue(bitmap != null)
        assertEquals(960, bitmap.width)
        assertEquals(1200, bitmap.height)
    }

    @Test
    fun `commit moves cropped image to portraits folder`() = runTest {
        val sourcePath = createTestImage(3000, 2000)
        val crop = CropSpec(rotationQuarterTurns = 0, scale = 1f, offsetX = 0f, offsetY = 0f)
        val croppedPath = manager.saveCropped(sourcePath, crop)!!
        val committedPath = manager.commit(croppedPath, deceasedId = 7)
        assertEquals("portraits/7.jpg", committedPath)
        val fileExists = NSFileManager.defaultManager.fileExistsAtPath(tempDir.path!! + "/portraits/7.jpg")
        assertTrue(fileExists)
    }

    @Test
    fun `moveToTrash and restoreFromTrash work correctly`() = runTest {
        val sourcePath = createTestImage(3000, 2000)
        val crop = CropSpec(rotationQuarterTurns = 0, scale = 1f, offsetX = 0f, offsetY = 0f)
        val croppedPath = manager.saveCropped(sourcePath, crop)!!
        val committedPath = manager.commit(croppedPath, deceasedId = 7)!!
        val trashPath = manager.moveToTrash(committedPath)
        assertEquals("portraits/tmp/trash-7.jpg", trashPath)
        assertFalse(NSFileManager.defaultManager.fileExistsAtPath(tempDir.path!! + "/portraits/7.jpg"))
        val restoredPath = manager.restoreFromTrash(trashPath!!)
        assertEquals("portraits/7.jpg", restoredPath)
        assertTrue(NSFileManager.defaultManager.fileExistsAtPath(tempDir.path!! + "/portraits/7.jpg"))
    }

    @Test
    fun `path outside portraits folder is rejected`() = runTest {
        createTestImage(100, 100, "portraits/9.jpg")
        listOf("../secret.txt", "portraits/../../secret.txt", "portraits/tmp/../../9.jpg", "portraits-other/9.jpg").forEach { outsidePath ->
            assertNull(manager.commit(outsidePath, deceasedId = 1), outsidePath)
            assertNull(manager.moveToTrash(outsidePath), outsidePath)
        }
    }

    @Test
    fun `cleanTemp removes all files in tmp folder`() = runTest {
        createTestImage(100, 100, "portraits/tmp/leftover.jpg")
        createTestImage(100, 100, "portraits/3.jpg")
        manager.cleanTemp()
        val tmpContents = NSFileManager.defaultManager.contentsOfDirectoryAtURL(
            tempDir.URLByAppendingPathComponent("portraits/tmp")!!,
            includingPropertiesForKeys = null,
            options = 0u,
            error = null,
        )
        assertTrue(tmpContents?.isEmpty() == true)
        assertTrue(NSFileManager.defaultManager.fileExistsAtPath(tempDir.path!! + "/portraits/3.jpg"))
    }

    private fun createTestImage(width: Int, height: Int, relativePath: String? = null): String {
        val surface = Surface.makeRasterN32Premul(width, height)
        val canvas = surface.canvas
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), org.jetbrains.skia.Paint().apply { color = 0xFFFF0000.toInt() })
        val encoded = surface.makeImageSnapshot().encodeToData(EncodedImageFormat.JPEG, 85)!!
        val bytes = encoded.getBytes(0, encoded.size)

        val portraitsDir = tempDir.URLByAppendingPathComponent("portraits")!!
        NSFileManager.defaultManager.createDirectoryAtURL(portraitsDir, withIntermediateDirectories = true, attributes = null, error = null)
        val tmpDir = portraitsDir.URLByAppendingPathComponent("tmp")!!
        NSFileManager.defaultManager.createDirectoryAtURL(tmpDir, withIntermediateDirectories = true, attributes = null, error = null)

        val path = relativePath ?: "portraits/tmp/source-${NSUUID().UUIDString}"
        val fileUrl = tempDir.URLByAppendingPathComponent(path)!!
        bytes.toNSData().writeToURL(fileUrl, atomically = true)
        return path
    }
}
