package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.paper_backdrop
import kotlinx.coroutines.Dispatchers
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment

class AppPaperBackdropState : Tag {
    var image: ImageBitmap? by mutableStateOf(null)
        private set

    private val fade = Animatable(0f)
    val alpha: Float get() = fade.value

    suspend fun load(isAnimated: Boolean) {
        val bitmap = withContextCatching(
            context = Dispatchers.Default,
            block = { getDrawableResourceBytes(getSystemResourceEnvironment(), Res.drawable.paper_backdrop).decodeToImageBitmap() },
            catch = { e ->
                log(tag).w(e) { "Paper backdrop failed to load" }
                null
            },
        ) ?: return
        image = bitmap
        if (isAnimated) {
            fade.animateTo(1f, tween(durationMillis = 200, easing = AppMotion.Easing.Standard))
        } else {
            fade.snapTo(1f)
        }
    }
}
