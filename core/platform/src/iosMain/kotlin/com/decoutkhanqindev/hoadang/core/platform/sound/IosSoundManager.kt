package com.decoutkhanqindev.hoadang.core.platform.sound

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSData

class IosSoundManager : SoundManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sounds = MutableStateFlow(emptyMap<String, NSData>())
    private val players = ArrayDeque<AVAudioPlayer>()

    init {
        setPlayInSilentMode(false)
    }

    @OptIn(ExperimentalResourceApi::class)
    override fun preload(ids: Collection<String>) {
        val missing = ids.filterNot(sounds.value::containsKey)
        if (missing.isEmpty()) return
        scope.launch {
            missing.forEach { id ->
                if (id !in SOUND_IDS) {
                    log(tag).w { "Unknown sound $id" }
                    return@forEach
                }
                withContextCatching(
                    context = Dispatchers.IO,
                    block = {
                        val data = Res.readBytes("$SOUND_DIR$id$SOUND_EXTENSION").toNSData()
                        sounds.update { it + (id to data) }
                    },
                    catch = { throwable -> log(tag).w(throwable) { "Sound $id failed to load" } },
                )
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun play(id: String, volume: Float) {
        val data = sounds.value[id] ?: run {
            preload(listOf(id))
            return
        }
        val player = AVAudioPlayer(data = data, error = null) ?: run {
            log(tag).w { "Sound $id could not be decoded" }
            return
        }
        player.volume = volume.coerceIn(0f, 1f)
        player.prepareToPlay()
        player.play()
        players.removeAll { !it.isPlaying() }
        players.addLast(player)
        if (players.size > MAX_PLAYERS) players.removeFirst().stop()
    }

    override fun stopAll() {
        players.forEach { it.stop() }
        players.clear()
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun setPlayInSilentMode(isEnabled: Boolean) {
        val session = AVAudioSession.sharedInstance()
        val category = if (isEnabled) AVAudioSessionCategoryPlayback else AVAudioSessionCategoryAmbient
        val isSet = session.setCategory(category, AVAudioSessionCategoryOptionMixWithOthers, null) && session.setActive(true, null)
        if (!isSet) log(tag).w { "Audio session category $category not set" }
    }

    companion object {
        private const val MAX_PLAYERS = 6
        private const val SOUND_DIR = "files/sounds/"
        private const val SOUND_EXTENSION = ".wav"
        private val SOUND_IDS = setOf(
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
