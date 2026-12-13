package com.vijay.rickmorty.ui.characterdetail

import com.vijay.rickmorty.MainDispatcherRule
import com.vijay.rickmorty.domain.util.DataError
import com.vijay.rickmorty.fakes.FakeCharacterRepository
import com.vijay.rickmorty.fakes.FakeFavoritesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Assisted injection pays off here: we call the constructor directly with an id.
 * No SavedStateHandle, no navigation library.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CharacterDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val characterRepository = FakeCharacterRepository()
    private val favoritesRepository = FakeFavoritesRepository()

    private fun createViewModel(id: Int = 7) = CharacterDetailViewModel(id, characterRepository, favoritesRepository)

    @Test
    fun `loads the character`() = runTest {
        val viewModel = createViewModel()
        // stateIn(WhileSubscribed) only runs while someone collects, just like the real UI.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        val state = viewModel.state.value
        assertTrue(state is CharacterDetailUiState.Success)
        assertEquals(7, (state as CharacterDetailUiState.Success).character.id)
    }

    @Test
    fun `toggling favorite updates the state through the repository flow`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        viewModel.onToggleFavorite()
        assertEquals(true, (viewModel.state.value as CharacterDetailUiState.Success).isFavorite)

        viewModel.onToggleFavorite()
        assertEquals(false, (viewModel.state.value as CharacterDetailUiState.Success).isFavorite)
    }

    @Test
    fun `failure shows error and retry recovers`() = runTest {
        characterRepository.errorToReturn = DataError.NOT_FOUND
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        assertEquals(CharacterDetailUiState.Error(DataError.NOT_FOUND), viewModel.state.value)

        characterRepository.errorToReturn = null
        viewModel.onRetry()

        assertTrue(viewModel.state.value is CharacterDetailUiState.Success)
    }
}
