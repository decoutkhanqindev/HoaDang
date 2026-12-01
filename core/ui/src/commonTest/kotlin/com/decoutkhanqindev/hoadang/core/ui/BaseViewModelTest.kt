package com.decoutkhanqindev.hoadang.core.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private data class TestState(val value: Int)

private sealed interface TestIntent {
    data object Increment : TestIntent
    data class SetValue(val newValue: Int) : TestIntent
    data class Notify(val message: String) : TestIntent
}

private data class TestEffect(val message: String)

private class TestViewModel : BaseViewModel<TestState, TestIntent, TestEffect>(TestState(0)) {
    override fun onIntent(intent: TestIntent) {
        when (intent) {
            TestIntent.Increment -> updateState { copy(value = value + 1) }
            is TestIntent.SetValue -> updateState { copy(value = intent.newValue) }
            is TestIntent.Notify -> sendEffect(TestEffect(intent.message))
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updateState changes state correctly`() {
        val viewModel = TestViewModel()

        assertEquals(TestState(0), viewModel.state.value)

        viewModel.onIntent(TestIntent.Increment)
        assertEquals(TestState(1), viewModel.state.value)
    }

    @Test
    fun `multiple state updates work correctly`() {
        val viewModel = TestViewModel()

        viewModel.onIntent(TestIntent.Increment)
        viewModel.onIntent(TestIntent.Increment)
        viewModel.onIntent(TestIntent.SetValue(10))

        assertEquals(TestState(10), viewModel.state.value)
    }

    @Test
    fun `sendEffect reaches an active collector`() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = TestViewModel()
        val received = mutableListOf<TestEffect>()
        val job = launch { viewModel.effect.collect { received.add(it) } }

        viewModel.onIntent(TestIntent.Notify("saved"))

        assertEquals(listOf(TestEffect("saved")), received)
        job.cancel()
    }

    @Test
    fun `sendEffect before a collector is kept until collected`() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = TestViewModel()
        viewModel.onIntent(TestIntent.Notify("early"))

        val received = mutableListOf<TestEffect>()
        val job = launch { viewModel.effect.collect { received.add(it) } }
        viewModel.onIntent(TestIntent.Notify("late"))

        assertEquals(listOf(TestEffect("early"), TestEffect("late")), received)
        job.cancel()
    }
}
