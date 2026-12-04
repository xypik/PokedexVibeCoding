package com.seintseintthu.pokedex.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Int,
    name: String,
    imageUrl: String,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(name, id) { viewModel.load(name, id, imageUrl) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(name.replaceFirstChar { it.uppercase() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Toggle favorite"
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null && state.detail == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(state.error ?: "Error loading Pokémon")
            }
            state.detail != null -> {
                val detail = state.detail!!
                Column(
                    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(model = detail.imageUrl.ifBlank { imageUrl }, contentDescription = detail.name, modifier = Modifier.size(220.dp))
                    Text("#%03d".format(detail.id), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(detail.name.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        detail.types.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Height: ${detail.height / 10.0} m")
                    Text("Weight: ${detail.weight / 10.0} kg")
                    Spacer(Modifier.height(16.dp))
                    Text("Abilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(detail.abilities.joinToString(" · "))
                    Spacer(Modifier.height(16.dp))
                    Text("Base stats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    detail.stats.forEach { (label, value) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label.replace('-', ' ').replaceFirstChar { it.uppercase() })
                            Text(value.toString(), fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { (value / 150f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
