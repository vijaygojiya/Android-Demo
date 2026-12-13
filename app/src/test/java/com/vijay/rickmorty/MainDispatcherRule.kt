package com.vijay.rickmorty

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * viewModelScope runs on Dispatchers.Main, which doesn't exist on the plain JVM (there's no
 * Android Looper). This JUnit rule swaps Main for a test dispatcher before each test and restores it after.
 *
 * UnconfinedTestDispatcher runs coroutines eagerly, so `init { load() }` has already finished
 * by the time the ViewModel constructor returns. That keeps the tests simple to read.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(testDispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
