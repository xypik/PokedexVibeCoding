package com.seintseintthu.pokedex.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class PokemonListResponse(
    val results: List<PokemonListItem>,
    val next: String?,
    val count: Int
)

data class PokemonListItem(val name: String, val url: String)

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val abilities: List<AbilitySlotDto>,
    val stats: List<StatSlotDto>
)

data class SpritesDto(val front_default: String?, val other: OtherSpritesDto?)
data class OtherSpritesDto(val official_artwork: OfficialArtworkDto?)
data class OfficialArtworkDto(val front_default: String?)
data class TypeSlotDto(val type: NamedResourceDto)
data class AbilitySlotDto(val ability: NamedResourceDto)
data class StatSlotDto(val base_stat: Int, val stat: NamedResourceDto)
data class NamedResourceDto(val name: String)

interface PokemonApi {
    @GET("pokemon")
    suspend fun getPokemonPage(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): PokemonListResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(@Path("name") name: String): PokemonDetailDto
}
