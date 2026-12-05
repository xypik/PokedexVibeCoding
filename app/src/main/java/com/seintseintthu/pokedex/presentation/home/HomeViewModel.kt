package com.seintseintthu.pokedex.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seintseintthu.pokedex.data.local.FavoritePokemon
import com.seintseintthu.pokedex.data.repository.UserPreferencesRepository
import com.seintseintthu.pokedex.domain.model.Pokemon
import com.seintseintthu.pokedex.domain.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val pokemon: List<Pokemon> = emptyList(),
    val favorites: List<FavoritePokemon> = emptyList(),
    val query: String = "",
    val selectedTab: Int = 0, // 0: All, 1: Favorites
    val isLoading: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: PokemonRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    private val _favorites = repository.observeFavorites()

    val useCompactGrid: StateFlow<Boolean> = preferencesRepository.useCompactGrid
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val uiState: StateFlow<HomeUiState> = combine(_uiState, _favorites) { state, favs ->
        state.copy(favorites = favs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    private var offset = 0
    private val pageSize = 40

    init {
        loadNextPage()
    }

    fun onQueryChange(value: String) = _uiState.update { it.copy(query = value) }

    fun onTabSelected(index: Int) = _uiState.update { it.copy(selectedTab = index) }

    fun loadNextPage() {
        if (_uiState.value.isLoading || _uiState.value.endReached) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val page = repository.getPokemonPage(offset, pageSize)
                _uiState.update {
                    it.copy(
                        pokemon = it.pokemon + page,
                        isLoading = false,
                        endReached = page.isEmpty()
                    )
                }
                offset += pageSize
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Unable to load Pokémon list"
                    )
                }
            }
        }
    }

    fun toggleFavorite(pokemon: Pokemon, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(pokemon.id)
            } else {
                repository.addFavorite(pokemon)
            }
        }
    }
}
