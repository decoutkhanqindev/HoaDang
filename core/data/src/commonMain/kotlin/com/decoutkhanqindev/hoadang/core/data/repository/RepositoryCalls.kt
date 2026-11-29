package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.recoverCatching
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.content.ContentPack
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

internal suspend inline fun <T> Tag.readOrFallback(
    fallback: T,
    context: CoroutineContext = EmptyCoroutineContext,
    crossinline block: suspend () -> T,
): T = withContextCatching(
    context = context,
    block = { block() },
    catch = { throwable ->
        log(tag).e(throwable) { "Read failed, using fallback" }
        fallback
    },
)

internal suspend inline fun <T> Tag.logOnFailure(
    context: CoroutineContext = EmptyCoroutineContext,
    crossinline block: suspend () -> T,
): T = withContextCatching(
    context = context,
    block = { block() },
    catch = { throwable ->
        log(tag).e(throwable) { "Call failed" }
        throw throwable
    },
)

internal suspend inline fun <T> Tag.readPack(
    loader: ContentPackLoader,
    fallback: T,
    crossinline block: (ContentPack) -> T,
): T = readOrFallback(fallback = fallback, context = Dispatchers.Default) { block(loader.pack()) }

internal fun <T> Flow<T>.orFallback(owner: Tag, fallback: T): Flow<T> = recoverCatching { throwable ->
    log(owner.tag).e(throwable) { "Flow failed, using fallback" }
    emit(fallback)
}
