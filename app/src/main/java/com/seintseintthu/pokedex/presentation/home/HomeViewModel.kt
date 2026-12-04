package com.seintseintthu.pokedex.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seintseintthu.pokedex.domain.model.Pokemon
import com.seintseintthu.pokedex.domain.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val pokemon: List<Pokemon> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var offset = 0
    private val pageSize = 30

    init { loadNextPage() }

    fun onQueryChange(value: String) = _uiState.update { it.copy(query = value) }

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
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Something went wrong") }
            }
        }
    }
}
