package com.vijay.rickmorty.ui.characterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vijay.rickmorty.domain.usecase.GetCharactersUseCase
import com.vijay.rickmorty.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * VIEWMODEL (the "VM" in MVVM).
 *
 * Responsibilities:
 *  - hold UI state and survive configuration changes (rotation, dark-mode switch)
 *  - turn user actions into use-case calls
 *  - turn results into new UI state
 *
 * NOT its job: Android Context, Views/Composables, string resources, navigation.
 * Because it has none of those, it can be unit tested on the plain JVM (see CharacterListViewModelTest).
 *
 * @HiltViewModel + @Inject constructor: Hilt builds it and supplies GetCharactersUseCase,
 * which needs CharacterRepository, which needs RickMortyApi + CharacterDao, and so on down the graph.
 */
@HiltViewModel
class CharacterListViewModel @Inject constructor(private val getCharacters: GetCharactersUseCase) : ViewModel() {

    // BACKING PROPERTY PATTERN: the mutable flow is private, so only this class can change state.
    // The UI gets a read-only StateFlow.
    private val _state = MutableStateFlow(CharacterListUiState())
    val state: StateFlow<CharacterListUiState> = _state.asStateFlow()

    // Channel = a queue. Each event is delivered to ONE collector exactly once (no replay).
    private val _events = Channel<CharacterListEvent>()
    val events: Flow<CharacterListEvent> = _events.receiveAsFlow()

    private var nextPage = 1
    private var loadJob: Job? = null
    private var hasShownOfflineNotice = false

    init {
        loadNextPage()
    }

    /** Single entry point for user actions. One function makes the screen's behavior easy to scan. */
    fun onAction(action: CharacterListAction) {
        when (action) {
            CharacterListAction.Retry -> loadNextPage()
            CharacterListAction.LoadMore -> loadNextPage()
        }
    }

    private fun loadNextPage() {
        // Guard: scrolling fires LoadMore many times. Ignore it while a request is in flight or at the end.
        if (loadJob?.isActive == true || _state.value.endReached) return

        val isFirstPage = nextPage == 1

        // viewModelScope is cancelled automatically when the ViewModel is cleared (entry popped),
        // so in-flight requests don't leak.
        loadJob = viewModelScope.launch {
            // update { } is atomic: it reads the latest state and writes a modified copy.
            // Always prefer it over `_state.value = _state.value.copy(...)`.
            _state.update {
                it.copy(isLoading = isFirstPage, isLoadingMore = !isFirstPage, error = null)
            }

            when (val result = getCharacters(nextPage)) {
                is AppResult.Success -> {
                    val page = result.data
                    nextPage++
                    _state.update {
                        it.copy(
                            characters = it.characters + page.characters,
                            isLoading = false,
                            isLoadingMore = false,
                            // Cached data can't tell us the real last page, so keep trying the network.
                            endReached = !page.hasNextPage && !page.isFromCache,
                        )
                    }
                    if (page.isFromCache && !hasShownOfflineNotice) {
                        hasShownOfflineNotice = true
                        _events.send(CharacterListEvent.ShowOfflineNotice)
                    }
                }

                is AppResult.Failure -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            // First page failed: nothing to show, so use the full-screen error.
                            // A later page failed: keep the list and show a snackbar instead.
                            error = if (isFirstPage) result.error else null,
                        )
                    }
                    if (!isFirstPage) _events.send(CharacterListEvent.ShowError(result.error))
                }
            }
        }
    }
}
