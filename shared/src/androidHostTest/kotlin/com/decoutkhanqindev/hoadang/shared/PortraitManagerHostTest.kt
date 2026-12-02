package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import android.net.Uri
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.portrait.AndroidPortraitManager
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class PortraitManagerHostTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val bridge = AndroidActivityBridge()
    private val portraits = File(context.filesDir, "portraits")

    private val noPermission = object : NotificationPermissionRequester {
        override fun shouldShowRationale(): Boolean = false

        override suspend fun request(): Boolean = false
    }

    private val noBackup = object : BackupFileRequester {
        override suspend fun create(suggestedName: String): Uri? = null

        override suspend fun open(): Uri? = null
    }

    private fun attachPicker(picked: Uri?) {
        bridge.attach(
            View(context),
            noPermission,
            noBackup,
            object : ImagePickRequester {
                override suspend fun pickImage(): Uri? = picked
            },
        )
    }

    private fun file(relativePath: String) = File(context.filesDir, relativePath)

    @Test
    fun `a picked image is copied to the temp folder and a large one is refused`() = runTest {
        val photo = File(context.cacheDir, "photo.jpg").apply { writeBytes(ByteArray(10) { it.toByte() }) }
        attachPicker(Uri.fromFile(photo))

        val path = AndroidPortraitManager(context, bridge).pickImage()

        assertTrue(path!!.startsWith("portraits/tmp/source-"))
        assertContentEquals(photo.readBytes(), file(path).readBytes())
        assertNull(AndroidPortraitManager(context, bridge, maxSourceBytes = 4).pickImage())
    }

    @Test
    fun `a cancelled picker or a missing activity returns nothing`() = runTest {
        assertNull(AndroidPortraitManager(context, bridge).pickImage())
        attachPicker(null)
        assertNull(AndroidPortraitManager(context, bridge).pickImage())
    }

    @Test
    fun `commit trash restore and delete keep the portrait under its person`() = runTest {
        val manager = AndroidPortraitManager(context, bridge)
        File(portraits, "tmp").mkdirs()
        file("portraits/tmp/crop.jpg").writeBytes(byteArrayOf(1, 2, 3))

        val committed = manager.commit("portraits/tmp/crop.jpg", deceasedId = 7)
        assertEquals("portraits/7.jpg", committed)
        assertFalse(file("portraits/tmp/crop.jpg").exists())

        val trash = manager.moveToTrash("portraits/7.jpg")
        assertEquals("portraits/tmp/trash-7.jpg", trash)
        assertFalse(file("portraits/7.jpg").exists())

        assertEquals("portraits/7.jpg", manager.restoreFromTrash(trash!!))
        assertContentEquals(byteArrayOf(1, 2, 3), file("portraits/7.jpg").readBytes())

        manager.delete("portraits/7.jpg")
        assertFalse(file("portraits/7.jpg").exists())
    }

    @Test
    fun `clean temp empties the temp folder and keeps saved portraits`() = runTest {
        File(portraits, "tmp").mkdirs()
        file("portraits/tmp/left.jpg").writeBytes(byteArrayOf(1))
        file("portraits/3.jpg").writeBytes(byteArrayOf(2))

        AndroidPortraitManager(context, bridge).cleanTemp()

        assertEquals(emptyList(), File(portraits, "tmp").list()!!.toList())
        assertTrue(file("portraits/3.jpg").exists())
    }

    @Test
    fun `paths outside the portraits folder and temp files are refused`() = runTest {
        file("secret.txt").writeBytes(byteArrayOf(9))
        val manager = AndroidPortraitManager(context, bridge)

        assertNull(manager.commit("portraits/../secret.txt", deceasedId = 1))
        assertNull(manager.moveToTrash("../secret.txt"))
        File(portraits, "tmp").mkdirs()
        file("portraits/tmp/pending.jpg").writeBytes(byteArrayOf(5))
        assertNull(manager.moveToTrash("portraits/tmp/pending.jpg"))
        manager.delete("portraits/../secret.txt")

        assertTrue(file("secret.txt").exists())
    }
}
