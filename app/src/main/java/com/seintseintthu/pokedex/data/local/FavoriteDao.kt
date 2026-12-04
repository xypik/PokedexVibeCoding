package com.seintseintthu.pokedex.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_pokemon ORDER BY id")
    fun observeFavorites(): Flow<List<FavoritePokemon>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_pokemon WHERE id = :pokemonId)")
    fun observeIsFavorite(pokemonId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(pokemon: FavoritePokemon)

    @Query("DELETE FROM favorite_pokemon WHERE id = :pokemonId")
    suspend fun removeFavorite(pokemonId: Int)
}
