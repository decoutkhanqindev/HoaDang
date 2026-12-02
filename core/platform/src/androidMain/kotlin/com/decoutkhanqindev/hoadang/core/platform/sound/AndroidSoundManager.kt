package com.decoutkhanqindev.hoadang.core.platform.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class AndroidSoundManager(
    private val context: Context,
    private val soundPool: SoundPool = defaultSoundPool(),
    loadDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SoundManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + loadDispatcher)
    private val sampleIds = ConcurrentHashMap<String, Int>()
    private val loadedSamples = ConcurrentHashMap.newKeySet<Int>()
    private val streams = ArrayDeque<Int>()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSamples += sampleId
            } else {
                sampleIds.entries.removeIf { it.value == sampleId }
                log(tag).w { "Sound sample $sampleId failed to load, status $status" }
            }
        }
    }

    override fun preload(ids: Collection<String>) {
        val missing = ids.filterNot(sampleIds::containsKey)
        if (missing.isEmpty()) return
        scope.launch {
            missing.forEach { id ->
                val resource = SoundResources.of(id)
                if (resource == null) {
                    log(tag).w { "Unknown sound $id" }
                } else {
                    sampleIds.computeIfAbsent(id) { soundPool.load(context, resource, 1) }
                }
            }
        }
    }

    override fun play(id: String, volume: Float) {
        val sampleId = sampleIds[id]
        if (sampleId == null) {
            preload(listOf(id))
            return
        }
        if (sampleId !in loadedSamples) return
        val level = volume.coerceIn(0f, 1f)
        val stream = soundPool.play(sampleId, level, level, 1, 0, 1f)
        if (stream != 0) remember(stream)
    }

    override fun stopAll() {
        val active = synchronized(streams) { streams.toList().also { streams.clear() } }
        active.forEach(soundPool::stop)
    }

    override fun setPlayInSilentMode(isEnabled: Boolean) = Unit

    private fun remember(stream: Int) {
        synchronized(streams) {
            streams.addLast(stream)
            if (streams.size > MAX_STREAMS) streams.removeFirst()
        }
    }

    companion object {
        private const val MAX_STREAMS = 6

        private fun defaultSoundPool(): SoundPool = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
    }
}
