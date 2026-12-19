package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import android.media.SoundPool
import android.net.Uri
import android.os.Looper
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.R
import com.decoutkhanqindev.hoadang.core.platform.screen.AndroidScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.sound.AndroidSoundManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.AndroidFileTransferManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileSaveResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class PlatformManagersHostTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val bridge = AndroidActivityBridge()
    private val view = View(context)

    private val noPermission = object : NotificationPermissionRequester {
        override fun shouldShowRationale(): Boolean = false

        override suspend fun request(): Boolean = false
    }

    private val noImage = object : ImagePickRequester {
        override suspend fun pickImage(): Uri? = null
    }

    private class FakeBackupFiles(private val created: Uri?, private val opened: Uri?) : BackupFileRequester {
        var createdName: String? = null

        override suspend fun create(suggestedName: String): Uri? {
            createdName = suggestedName
            return created
        }

        override suspend fun open(): Uri? = opened
    }

    private fun idleMain() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `keep awake holds the screen on until every owner lets go`() {
        bridge.attach(view, noPermission, FakeBackupFiles(null, null), noImage)
        val manager = AndroidScreenAwakeManager(bridge)

        manager.setKeepAwake("reader", true)
        manager.setKeepAwake("meditation", true)
        manager.setKeepAwake("reader", false)
        idleMain()
        assertTrue(view.keepScreenOn)

        manager.setKeepAwake("meditation", false)
        idleMain()
        assertFalse(view.keepScreenOn)
    }

    @Test
    fun `keep awake reaches a new activity when it resumes`() {
        val manager = AndroidScreenAwakeManager(bridge)
        manager.setKeepAwake("reader", true)
        idleMain()

        bridge.attach(view, noPermission, FakeBackupFiles(null, null), noImage)
        bridge.onResume()
        idleMain()

        assertTrue(view.keepScreenOn)
    }

    @Test
    fun `save backup writes the bytes to the chosen file`() = runTest {
        val file = File(context.cacheDir, "save.zip")
        val files = FakeBackupFiles(created = Uri.fromFile(file), opened = null)
        bridge.attach(view, noPermission, files, noImage)

        val result = AndroidFileTransferManager(context, bridge).saveBackup(byteArrayOf(1, 2, 3), "hoadang-20261202.zip")

        assertEquals(FileSaveResult.SAVED, result)
        assertEquals("hoadang-20261202.zip", files.createdName)
        assertContentEquals(byteArrayOf(1, 2, 3), file.readBytes())
    }

    @Test
    fun `pick backup reads the chosen file and refuses one over the limit`() = runTest {
        val file = File(context.cacheDir, "pick.zip").apply { writeBytes(byteArrayOf(4, 5, 6, 7)) }
        bridge.attach(view, noPermission, FakeBackupFiles(created = null, opened = Uri.fromFile(file)), noImage)

        assertContentEquals(byteArrayOf(4, 5, 6, 7), AndroidFileTransferManager(context, bridge).pickBackup())
        assertNull(AndroidFileTransferManager(context, bridge, maxBackupBytes = 3).pickBackup())
    }

    @Test
    fun `a cancelled picker or a missing activity changes nothing`() = runTest {
        val manager = AndroidFileTransferManager(context, bridge)
        assertEquals(FileSaveResult.CANCELLED, manager.saveBackup(byteArrayOf(1), "hoadang-20261202.zip"))
        assertNull(manager.pickBackup())

        bridge.attach(view, noPermission, FakeBackupFiles(created = null, opened = null), noImage)
        assertEquals(FileSaveResult.CANCELLED, manager.saveBackup(byteArrayOf(1), "hoadang-20261202.zip"))
        assertNull(manager.pickBackup())
    }

    @Test
    fun `a sound plays only after its file has loaded and a failed load is retried`() {
        val pool = SoundPool.Builder().build()
        val manager = AndroidSoundManager(context, pool, Dispatchers.Unconfined)

        manager.preload(listOf("mo_small", "bell_small", "unknown"))
        manager.play("mo_small", 0.7f)
        assertFalse(shadowOf(pool).wasResourcePlayed(R.raw.mo_small))

        shadowOf(pool).notifyResourceLoaded(R.raw.mo_small, true)
        shadowOf(pool).notifyResourceLoaded(R.raw.bell_small, false)
        idleMain()
        manager.play("mo_small", 0.7f)
        manager.play("bell_small", 0.7f)
        manager.play("unknown", 0.7f)
        manager.stopAll()

        assertTrue(shadowOf(pool).wasResourcePlayed(R.raw.mo_small))
        assertFalse(shadowOf(pool).wasResourcePlayed(R.raw.bell_small))

        manager.preload(listOf("bell_small"))
        shadowOf(pool).notifyResourceLoaded(R.raw.bell_small, true)
        idleMain()
        manager.play("bell_small", 0.7f)
        assertTrue(shadowOf(pool).wasResourcePlayed(R.raw.bell_small))
    }

    @Test
    fun `a sound played before preload is loaded for the next strike`() {
        val pool = SoundPool.Builder().build()
        val manager = AndroidSoundManager(context, pool, Dispatchers.Unconfined)

        manager.play("khanh", 1f)
        assertFalse(shadowOf(pool).wasResourcePlayed(R.raw.khanh))

        shadowOf(pool).notifyResourceLoaded(R.raw.khanh, true)
        idleMain()
        manager.play("khanh", 1f)

        assertTrue(shadowOf(pool).wasResourcePlayed(R.raw.khanh))
    }
}
