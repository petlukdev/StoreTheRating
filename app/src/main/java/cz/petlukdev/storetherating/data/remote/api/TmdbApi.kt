package cz.petlukdev.storetherating.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApi {
    @GET("authentication")
    suspend fun validateApiKey(
        @Query("api_key") apiKey: String
    ): TmdbAuthResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "en-US"
    ): TmdbResponse
}

data class TmdbAuthResponse(val success: Boolean = false)
data class TmdbResponse(val results: List<TmdbItem> = emptyList())
data class TmdbItem(
    val id: Int,
    val media_type: String?,
    val title: String?,
    val name: String?,
    val overview: String?,
    val poster_path: String?,
    val release_date: String?,
    val first_air_date: String?,
    val genre_ids: List<Int>? = null
)