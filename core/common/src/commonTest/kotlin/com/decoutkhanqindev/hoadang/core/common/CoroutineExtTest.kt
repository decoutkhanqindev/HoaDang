package com.decoutkhanqindev.hoadang.core.common

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CoroutineExtTest {
    @Test
    fun `suspendRunCatching returns success for successful block`() = runTest {
        val result = suspendRunCatching { 42 }
        assertTrue(result.isSuccess)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `suspendRunCatching returns failure for exception`() = runTest {
        val result = suspendRunCatching { throw IllegalStateException("error") }
        assertTrue(result.isFailure)
        val e = result.exceptionOrNull()
        assertTrue(e is IllegalStateException)
        assertEquals("error", e.message)
    }

    @Test
    fun `suspendRunCatching rethrows CancellationException`() = runTest {
        assertFailsWith<CancellationException> {
            suspendRunCatching { throw CancellationException("cancelled") }
        }
    }

    @Test
    fun `withContextCatching returns value for successful block`() = runTest {
        val result = withContextCatching(
            block = { 42 },
            catch = { -1 }
        )
        assertEquals(42, result)
    }

    @Test
    fun `withContextCatching calls catch and returns fallback on exception`() = runTest {
        var catchCalled = false
        val result = withContextCatching(
            block = { throw IllegalStateException("error") },
            catch = {
                catchCalled = true
                "fallback"
            }
        )
        assertTrue(catchCalled)
        assertEquals("fallback", result)
    }

    @Test
    fun `withContextCatching rethrows CancellationException`() = runTest {
        assertFailsWith<CancellationException> {
            withContextCatching(
                block = { throw CancellationException("cancelled") },
                catch = { "fallback" }
            )
        }
    }

    @Test
    fun `collectCatching receives all values before exception`() = runTest {
        val flow = flow {
            emit(1)
            emit(2)
            throw IllegalStateException("error")
        }

        val received = mutableListOf<Int>()
        var catchCount = 0

        flow.collectCatching(
            block = { received.add(it) },
            catch = { catchCount++ }
        )

        assertEquals(listOf(1, 2), received)
        assertEquals(1, catchCount)
    }

    @Test
    fun `collectCatching rethrows CancellationException`() = runTest {
        val flow = flow<Int> { throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> {
            flow.collectCatching(
                block = {},
                catch = {}
            )
        }
    }

    @Test
    fun `recoverCatching emits fallback on error`() = runTest {
        val flow = flow<Int> { throw IllegalStateException("error") }
            .recoverCatching { emit(-1) }

        val result = flow.toList()
        assertEquals(listOf(-1), result)
    }

    @Test
    fun `recoverCatching rethrows CancellationException`() = runTest {
        val flow = flow<Int> { throw CancellationException("cancelled") }
            .recoverCatching { emit(-1) }

        assertFailsWith<CancellationException> {
            flow.collect { }
        }
    }

    @Test
    fun `launchNonCancellable finishes its work when the scope is cancelled midway`() = runTest {
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        var isDone = false

        scope.launchNonCancellable {
            delay(1_000)
            isDone = true
        }
        scope.cancel()
        advanceUntilIdle()

        assertTrue(isDone)
    }

    @Test
    fun `launchNonCancellable still runs when the scope is already cancelled`() = runTest {
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        scope.cancel()
        var isDone = false

        scope.launchNonCancellable { isDone = true }
        advanceUntilIdle()

        assertTrue(isDone)
    }
}
