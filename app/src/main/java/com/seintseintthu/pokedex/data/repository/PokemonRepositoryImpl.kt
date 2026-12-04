package com.seintseintthu.pokedex.data.repository

import com.seintseintthu.pokedex.data.local.FavoriteDao
import com.seintseintthu.pokedex.data.local.FavoritePokemon
import com.seintseintthu.pokedex.data.remote.PokemonApi
import com.seintseintthu.pokedex.domain.model.Pokemon
import com.seintseintthu.pokedex.domain.model.PokemonDetail
import com.seintseintthu.pokedex.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val api: PokemonApi,
    private val favoriteDao: FavoriteDao
) : PokemonRepository {
    override suspend fun getPokemonPage(offset: Int, limit: Int): List<Pokemon> =
        api.getPokemonPage(offset, limit).results.mapNotNull { item ->
            val id = item.url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: return@mapNotNull null
            Pokemon(id, item.name, artworkUrl(id))
        }

    override suspend fun getPokemonDetail(name: String): PokemonDetail {
        val dto = api.getPokemonDetail(name)
        return PokemonDetail(
            id = dto.id,
            name = dto.name,
            height = dto.height,
            weight = dto.weight,
            imageUrl = dto.sprites.other?.official_artwork?.front_default
                ?: dto.sprites.front_default.orEmpty(),
            types = dto.types.map { it.type.name },
            abilities = dto.abilities.map { it.ability.name },
            stats = dto.stats.map { it.stat.name to it.base_stat }
        )
    }

    override fun observeFavorites(): Flow<List<FavoritePokemon>> = favoriteDao.observeFavorites()
    override fun observeIsFavorite(id: Int): Flow<Boolean> = favoriteDao.observeIsFavorite(id)
    override suspend fun addFavorite(pokemon: Pokemon) {
        favoriteDao.addFavorite(FavoritePokemon(pokemon.id, pokemon.name, pokemon.imageUrl))
    }
    override suspend fun removeFavorite(id: Int) = favoriteDao.removeFavorite(id)

    private fun artworkUrl(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}
