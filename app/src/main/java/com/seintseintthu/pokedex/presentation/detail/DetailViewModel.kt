package com.seintseintthu.pokedex.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seintseintthu.pokedex.domain.model.Pokemon
import com.seintseintthu.pokedex.domain.model.PokemonDetail
import com.seintseintthu.pokedex.domain.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val detail: PokemonDetail? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
    private var selectedPokemon: Pokemon? = null

    fun load(name: String, id: Int, imageUrl: String) {
        if (selectedPokemon?.name == name) return
        selectedPokemon = Pokemon(id, name, imageUrl)
        viewModelScope.launch {
            launch {
                repository.observeIsFavorite(id).collect { favorite ->
                    _uiState.update { it.copy(isFavorite = favorite) }
                }
            }
            try {
                val detail = repository.getPokemonDetail(name)
                _uiState.update { it.copy(detail = detail, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Unable to load Pokémon") }
            }
        }
    }

    fun toggleFavorite() {
        val pokemon = selectedPokemon ?: return
        viewModelScope.launch {
            if (_uiState.value.isFavorite) repository.removeFavorite(pokemon.id)
            else repository.addFavorite(pokemon)
        }
    }
}
