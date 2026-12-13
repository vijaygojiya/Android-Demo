package com.vijay.rickmorty.ui.characterdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.vijay.rickmorty.R
import com.vijay.rickmorty.domain.model.Character
import com.vijay.rickmorty.domain.model.CharacterStatus
import com.vijay.rickmorty.ui.common.ErrorView
import com.vijay.rickmorty.ui.common.LoadingView
import com.vijay.rickmorty.ui.common.StatusLabel
import com.vijay.rickmorty.ui.common.toMessageRes
import com.vijay.rickmorty.ui.theme.RickMortyTheme

@Composable
fun CharacterDetailRoute(onBack: () -> Unit, viewModel: CharacterDetailViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CharacterDetailScreen(
        state = state,
        // dropUnlessResumed: ignore a second back tap while the exit transition is running.
        onBack = dropUnlessResumed(block = onBack),
        onRetry = viewModel::onRetry,
        onToggleFavorite = viewModel::onToggleFavorite,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    state: CharacterDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (state is CharacterDetailUiState.Success) {
                        Text(state.character.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // flips for RTL languages
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (state is CharacterDetailUiState.Success) {
                        FavoriteButton(isFavorite = state.isFavorite, onClick = onToggleFavorite)
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        // Exhaustive `when` over the sealed interface: add a new state and this stops compiling
        // until you handle it.
        when (state) {
            CharacterDetailUiState.Loading -> LoadingView(contentModifier)

            is CharacterDetailUiState.Error -> ErrorView(
                messageRes = state.error.toMessageRes(),
                onRetry = onRetry,
                modifier = contentModifier,
            )

            is CharacterDetailUiState.Success -> CharacterDetailContent(
                character = state.character,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            // Accessibility: describe the ACTION a tap performs, so TalkBack users know what happens.
            contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CharacterDetailContent(character: Character, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // fine for a fixed, small amount of content
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // COIL, advanced usage: an ImageRequest gives per-request control (crossfade, size,
        // transformations, cache policies, listeners, placeholder/error images...).
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(character.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )

        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        StatusLabel(status = character.status, species = character.species)

        HorizontalDivider()

        InfoRow(label = stringResource(R.string.label_species), value = character.species)
        InfoRow(label = stringResource(R.string.label_gender), value = character.gender)
        InfoRow(label = stringResource(R.string.label_origin), value = character.originName)
        InfoRow(label = stringResource(R.string.label_location), value = character.locationName)
        InfoRow(
            label = stringResource(R.string.label_episodes),
            value = character.episodeCount.toString(),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterDetailScreenPreview() {
    RickMortyTheme {
        CharacterDetailScreen(
            state = CharacterDetailUiState.Success(
                character = Character(
                    id = 1,
                    name = "Morty Smith",
                    status = CharacterStatus.ALIVE,
                    species = "Human",
                    gender = "Male",
                    originName = "unknown",
                    locationName = "Citadel of Ricks",
                    imageUrl = "",
                    episodeCount = 51,
                ),
                isFavorite = true,
            ),
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
        )
    }
}
