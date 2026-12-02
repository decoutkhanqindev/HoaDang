package com.decoutkhanqindev.hoadang.shared

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import androidx.compose.ui.graphics.toPixelMap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.portrait.AndroidPortraitManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class PortraitManagerDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val manager = AndroidPortraitManager(context, AndroidActivityBridge())

    private fun writeHalves(name: String, width: Int, height: Int, orientation: Int?): String {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawRect(0f, 0f, width / 2f, height.toFloat(), Paint().apply { color = Color.RED })
        canvas.drawRect(width / 2f, 0f, width.toFloat(), height.toFloat(), Paint().apply { color = Color.BLUE })
        val file = File(context.filesDir, "portraits/tmp/$name").apply { parentFile?.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        if (orientation != null) {
            ExifInterface(file.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                setAttribute(ExifInterface.TAG_GPS_LATITUDE, "21/1,1/1,0/1")
                saveAttributes()
            }
        }
        return "portraits/tmp/$name"
    }

    private fun isReddish(color: Int) = Color.red(color) > 200 && Color.blue(color) < 60

    private fun isBluish(color: Int) = Color.blue(color) > 200 && Color.red(color) < 60

    @Test
    fun `a large photo is scaled down for the crop screen`() = runTest {
        val path = writeHalves("large.jpg", 4000, 3000, orientation = null)

        val image = manager.loadForCrop(path)!!

        assertEquals(1600, image.width)
        assertEquals(1200, image.height)
    }

    @Test
    fun `the exif orientation is applied when loading`() = runTest {
        val path = writeHalves("rotated.jpg", 400, 200, orientation = ExifInterface.ORIENTATION_ROTATE_90)

        val image = manager.loadForCrop(path)!!
        val pixels = image.toPixelMap()

        assertEquals(200, image.width)
        assertEquals(400, image.height)
        assertTrue(pixels[100, 50].red > 0.8f && pixels[100, 50].blue < 0.25f)
        assertTrue(pixels[100, 350].blue > 0.8f && pixels[100, 350].red < 0.25f)
    }

    @Test
    fun `the saved portrait is a clean 960 by 1200 jpeg of the framed part`() = runTest {
        val path = writeHalves("source.jpg", 2000, 1000, orientation = null)

        val saved = manager.saveCropped(path, CropSpec(rotationQuarterTurns = 0, scale = 1f, offsetX = 0.75f, offsetY = 0f))!!

        val file = File(context.filesDir, saved)
        val bitmap = BitmapFactory.decodeFile(file.path)
        assertEquals(960, bitmap.width)
        assertEquals(1200, bitmap.height)
        assertTrue(isReddish(bitmap.getPixel(480, 600)))
        assertEquals(null, ExifInterface(file.path).getAttribute(ExifInterface.TAG_GPS_LATITUDE))
        manager.cleanTemp()
    }

    @Test
    fun `turning the photo a quarter brings the other half into the frame`() = runTest {
        val path = writeHalves("turn.jpg", 2000, 1000, orientation = null)

        val saved = manager.saveCropped(path, CropSpec(rotationQuarterTurns = 1, scale = 1f, offsetX = 0f, offsetY = 0.5f))!!

        val bitmap = BitmapFactory.decodeFile(File(context.filesDir, saved).path)
        assertTrue(isReddish(bitmap.getPixel(480, 100)))
        assertTrue(isBluish(bitmap.getPixel(480, 1100)))
        manager.cleanTemp()
    }
}
