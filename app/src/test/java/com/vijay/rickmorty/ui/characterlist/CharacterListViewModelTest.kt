package com.vijay.rickmorty.ui.characterlist

import com.vijay.rickmorty.MainDispatcherRule
import com.vijay.rickmorty.domain.usecase.GetCharactersUseCase
import com.vijay.rickmorty.domain.util.DataError
import com.vijay.rickmorty.fakes.FakeCharacterRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * ViewModel tests run on the plain JVM: no emulator, under a second each.
 * Pattern: Arrange (set up the fake) -> Act (create the VM / send an action) -> Assert (check state).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CharacterListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeCharacterRepository

    @Before
    fun setUp() {
        repository = FakeCharacterRepository()
    }

    // Wire the REAL use case to the FAKE repository. We test VM + use case together.
    private fun createViewModel() = CharacterListViewModel(GetCharactersUseCase(repository))

    @Test
    fun `init loads the first page`() {
        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertEquals(FakeCharacterRepository.PAGE_SIZE, state.characters.size)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(listOf(1), repository.requestedPages)
    }

    @Test
    fun `first page failure shows full screen error`() {
        repository.errorToReturn = DataError.NO_INTERNET

        val viewModel = createViewModel()

        assertEquals(DataError.NO_INTERNET, viewModel.state.value.error)
        assertTrue(viewModel.state.value.characters.isEmpty())
    }

    @Test
    fun `retry after failure loads the first page`() {
        repository.errorToReturn = DataError.SERVER
        val viewModel = createViewModel()

        repository.errorToReturn = null
        viewModel.onAction(CharacterListAction.Retry)

        assertNull(viewModel.state.value.error)
        assertEquals(FakeCharacterRepository.PAGE_SIZE, viewModel.state.value.characters.size)
    }

    @Test
    fun `load more appends pages until the end is reached`() {
        repository.totalPages = 2
        val viewModel = createViewModel()

        viewModel.onAction(CharacterListAction.LoadMore) // page 2, the last one
        viewModel.onAction(CharacterListAction.LoadMore) // ignored: end reached

        val state = viewModel.state.value
        assertEquals(FakeCharacterRepository.PAGE_SIZE * 2, state.characters.size)
        assertTrue(state.endReached)
        assertEquals(listOf(1, 2), repository.requestedPages)
    }

    @Test
    fun `load more failure keeps the list and sends a one-off error event`() = runTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        repository.errorToReturn = DataError.TIMEOUT
        viewModel.onAction(CharacterListAction.LoadMore)

        assertEquals(FakeCharacterRepository.PAGE_SIZE, viewModel.state.value.characters.size)
        assertNull(viewModel.state.value.error) // no full-screen error, the list stays visible
        assertEquals(listOf(CharacterListEvent.ShowError(DataError.TIMEOUT)), events)
    }

    @Test
    fun `cached data shows the offline notice once and never marks the end`() = runTest {
        repository.returnFromCache = true
        repository.totalPages = 1
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(CharacterListAction.LoadMore)

        assertFalse(viewModel.state.value.endReached)
        assertEquals(listOf(CharacterListEvent.ShowOfflineNotice), events)
    }

    // The init{} load runs before we can start collecting. Channels BUFFER undelivered events,
    // so an event sent during init is still received here.
    private fun kotlinx.coroutines.test.TestScope.collectEvents(
        viewModel: CharacterListViewModel,
    ): List<CharacterListEvent> {
        val events = mutableListOf<CharacterListEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.toList(events)
        }
        return events
    }
}
