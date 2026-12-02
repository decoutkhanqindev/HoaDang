package com.decoutkhanqindev.hoadang.core.platform.sound

interface SoundManager {
    fun preload(ids: Collection<String>)

    fun play(id: String, volume: Float)

    fun stopAll()

    fun setPlayInSilentMode(isEnabled: Boolean)
}
