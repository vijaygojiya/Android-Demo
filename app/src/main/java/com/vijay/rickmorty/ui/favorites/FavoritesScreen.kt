package com.vijay.rickmorty.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vijay.rickmorty.R
import com.vijay.rickmorty.ui.characterlist.components.CharacterCard
import com.vijay.rickmorty.ui.common.LoadingView
import com.vijay.rickmorty.ui.common.plus
import com.vijay.rickmorty.ui.theme.RickMortyTheme

@Composable
fun FavoritesRoute(onCharacterClick: (Int) -> Unit, viewModel: FavoritesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FavoritesScreen(state = state, onCharacterClick = onCharacterClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(state: FavoritesUiState, onCharacterClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.favorites_title)) }) },
    ) { innerPadding ->
        when (state) {
            FavoritesUiState.Loading -> LoadingView(Modifier.padding(innerPadding))

            FavoritesUiState.Empty -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.favorites_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            is FavoritesUiState.Success -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                contentPadding = innerPadding.plus(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = state.characters,
                    key = { it.id },
                    contentType = { CONTENT_TYPE_CHARACTER },
                ) { character ->
                    CharacterCard(character = character, onClick = { onCharacterClick(character.id) })
                }
            }
        }
    }
}

private const val CONTENT_TYPE_CHARACTER = "character"

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenEmptyPreview() {
    RickMortyTheme {
        FavoritesScreen(state = FavoritesUiState.Empty, onCharacterClick = {})
    }
}
