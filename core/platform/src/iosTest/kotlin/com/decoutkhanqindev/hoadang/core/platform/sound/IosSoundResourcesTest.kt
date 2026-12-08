package com.decoutkhanqindev.hoadang.core.platform.sound

import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.test.Test
import kotlin.test.assertEquals

class IosSoundResourcesTest {
    @OptIn(ExperimentalResourceApi::class)
    @Test
    fun `every sound file is bundled as a wav`() = runTest {
        SOUND_IDS.forEach { id ->
            val header = Res.readBytes("files/sounds/$id.wav").take(4).toByteArray().decodeToString()
            assertEquals("RIFF", header, "Sound $id")
        }
    }

    companion object {
        private val SOUND_IDS = listOf(
            "mo_small",
            "mo_large",
            "mo_bamboo",
            "mo_three",
            "bell_small",
            "bell_family",
            "bell_temple",
            "khanh",
            "bead",
        )
    }
}
