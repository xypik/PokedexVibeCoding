package com.seintseintthu.pokedex.domain.repository

import com.seintseintthu.pokedex.data.local.FavoritePokemon
import com.seintseintthu.pokedex.domain.model.Pokemon
import com.seintseintthu.pokedex.domain.model.PokemonDetail
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    suspend fun getPokemonPage(offset: Int, limit: Int): List<Pokemon>
    suspend fun getPokemonDetail(name: String): PokemonDetail
    fun observeFavorites(): Flow<List<FavoritePokemon>>
    fun observeIsFavorite(id: Int): Flow<Boolean>
    suspend fun addFavorite(pokemon: Pokemon)
    suspend fun removeFavorite(id: Int)
}
