package cz.petlukdev.storetherating.data.remote.api

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface TwitchAuthApi {
    @POST("oauth2/token")
    suspend fun getAccessToken(
        @Query("client_id") clientId: String,
        @Query("client_secret") clientSecret: String,
        @Query("grant_type") grantType: String = "client_credentials"
    ): TwitchTokenResponse
}

data class TwitchTokenResponse(
    val access_token: String,
    val expires_in: Long
)

interface IgdbApi {
    @POST("games")
    suspend fun searchGames(
        @Header("Client-ID") clientId: String,
        @Header("Authorization") authorization: String,
        @Body queryBody: RequestBody
    ): List<IgdbGameDto>
}

data class IgdbGameDto(
    val id: Long,
    val name: String,
    val summary: String?,
    val first_release_date: Long?,
    val cover: IgdbCoverDto?,
    val genres: List<IgdbGenreDto>?,
    val platforms: List<IgdbPlatformDto>?,
    val game_type: IgdbGameTypeDto?
)

data class IgdbCoverDto(val image_id: String?)
data class IgdbGenreDto(val name: String)
data class IgdbPlatformDto(val abbreviation: String?, val name: String?)
data class IgdbGameTypeDto(val type: String?)