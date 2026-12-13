package com.vijay.rickmorty.ui.characterlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vijay.rickmorty.R
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterStatus
import com.vijay.rickmorty.ui.characterlist.components.CharacterCard
import com.vijay.rickmorty.ui.common.ErrorView
import com.vijay.rickmorty.ui.common.LoadingView
import com.vijay.rickmorty.ui.common.ObserveAsEvents
import com.vijay.rickmorty.ui.common.plus
import com.vijay.rickmorty.ui.common.toMessageRes
import com.vijay.rickmorty.ui.theme.RickMortyTheme
import kotlinx.coroutines.launch

/*
 * ROUTE vs SCREEN: a pattern worth stealing for every screen you build.
 *
 *  CharacterListRoute  (STATEFUL)  - talks to the ViewModel, collects state and events.
 *  CharacterListScreen (STATELESS) - plain parameters in, callbacks out. Knows nothing about
 *                                    ViewModels or Hilt, so @Preview and UI tests just work.
 */

@Composable
fun CharacterListRoute(
    onCharacterClick: (Int) -> Unit,
    // Scoped to this NavEntry thanks to rememberViewModelStoreNavEntryDecorator (see NavigationState).
    viewModel: CharacterListViewModel = hiltViewModel(),
) {
    // collectAsStateWithLifecycle stops collecting when the app goes to the background,
    // unlike plain collectAsState. Use this one for ViewModel flows on Android.
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    ObserveAsEvents(viewModel.events) { event ->
        val messageRes = when (event) {
            is CharacterListEvent.ShowError -> event.error.toMessageRes()
            CharacterListEvent.ShowOfflineNotice -> R.string.offline_notice
        }
        scope.launch { snackbarHostState.showSnackbar(resources.getString(messageRes)) }
    }

    CharacterListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onCharacterClick = onCharacterClick,
        onAction = viewModel::onAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    state: CharacterListUiState,
    snackbarHostState: SnackbarHostState,
    onCharacterClick: (Int) -> Unit,
    onAction: (CharacterListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.characters_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(innerPadding))

            state.error != null -> ErrorView(
                messageRes = state.error.toMessageRes(),
                onRetry = { onAction(CharacterListAction.Retry) },
                modifier = Modifier.padding(innerPadding),
            )

            else -> CharacterList(
                characters = state.characters,
                isLoadingMore = state.isLoadingMore,
                contentPadding = innerPadding.plus(16.dp),
                onCharacterClick = onCharacterClick,
                onLoadMore = { onAction(CharacterListAction.LoadMore) },
                modifier = Modifier.consumeWindowInsets(innerPadding),
            )
        }
    }
}

@Composable
private fun CharacterList(
    characters: List<Character>,
    isLoadingMore: Boolean,
    contentPadding: PaddingValues,
    onCharacterClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    // derivedStateOf: the scroll position changes every frame, but we only want to react when this
    // BOOLEAN flips. Without it, every scrolled pixel would recompose this composable.
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - PREFETCH_DISTANCE
        }
    }

    // LaunchedEffect(key): runs when it enters composition and again whenever `key` changes.
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onLoadMore()
    }

    // LazyColumn is Compose's RecyclerView: only visible items are composed.
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = characters,
            // key: a STABLE id lets Compose keep each item's state and animate correctly when
            // the list changes. Without it, items are tracked by position.
            key = { it.id },
            // contentType: lets Compose reuse compositions between items of the same type while scrolling.
            contentType = { CONTENT_TYPE_CHARACTER },
        ) { character ->
            CharacterCard(
                character = character,
                onClick = { onCharacterClick(character.id) },
            )
        }

        if (isLoadingMore) {
            item(key = KEY_LOADING_MORE, contentType = CONTENT_TYPE_LOADING) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

private const val PREFETCH_DISTANCE = 5
private const val KEY_LOADING_MORE = "loading_more"
private const val CONTENT_TYPE_CHARACTER = "character"
private const val CONTENT_TYPE_LOADING = "loading"

// --- Previews: these work because CharacterListScreen is stateless. ---

private val previewCharacters = List(5) { index ->
    Character(
        id = index,
        name = "Rick Sanchez $index",
        status = CharacterStatus.entries[index % CharacterStatus.entries.size],
        species = "Human",
        gender = "Male",
        originName = "Earth (C-137)",
        locationName = "Citadel of Ricks",
        imageUrl = "",
        episodeCount = 51,
    )
}

@Preview(showBackground = true)
@Composable
private fun CharacterListScreenPreview() {
    RickMortyTheme {
        CharacterListScreen(
            state = CharacterListUiState(characters = previewCharacters, isLoadingMore = true),
            snackbarHostState = remember { SnackbarHostState() },
            onCharacterClick = {},
            onAction = {},
        )
    }
}
