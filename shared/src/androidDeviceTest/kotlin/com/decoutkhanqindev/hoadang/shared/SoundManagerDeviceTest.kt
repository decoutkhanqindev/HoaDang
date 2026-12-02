package com.decoutkhanqindev.hoadang.shared

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.platform.sound.AndroidSoundManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SoundManagerDeviceTest {
    @Test
    fun `every placeholder sound loads and plays on the device`() = runTest {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val manager = AndroidSoundManager(context)
        val ids = listOf("mo_small", "mo_large", "mo_bamboo", "mo_three", "bell_small", "bell_family", "bell_temple", "khanh", "bead")

        manager.preload(ids)
        withContext(Dispatchers.Default) { delay(2_000) }
        ids.forEach { id ->
            manager.play(id, 0.8f)
            withContext(Dispatchers.Default) { delay(400) }
        }
        withContext(Dispatchers.Default) { delay(1_000) }
        manager.stopAll()
    }
}
