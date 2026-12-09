package cz.petlukdev.storetherating.data.repository

import cz.petlukdev.storetherating.data.local.ApiKeysPreferences
import cz.petlukdev.storetherating.data.local.UserApiKeys
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.remote.api.IgdbApi
import cz.petlukdev.storetherating.data.remote.api.OpenLibraryApi
import cz.petlukdev.storetherating.data.remote.api.TmdbApi
import cz.petlukdev.storetherating.data.remote.api.TwitchAuthApi
import cz.petlukdev.storetherating.data.remote.model.OnlineSearchResult
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.time.ZoneId

class OnlineSearchRepository(
    private val apiKeysPreferences: ApiKeysPreferences,
    private val tmdbApi: TmdbApi,
    private val twitchAuthApi: TwitchAuthApi,
    private val igdbApi: IgdbApi,
    private val openLibraryApi: OpenLibraryApi
) {
    suspend fun search(query: String, type: MediaType): List<OnlineSearchResult> {
        if (query.isBlank()) return emptyList()
        val keys = apiKeysPreferences.apiKeysFlow.first()

        if (!keys.hasAnyOnlineSearchEnabled) return emptyList()

        return when (type) {
            MediaType.MOVIE, MediaType.TV_SHOW -> searchTmdb(query, type, keys)
            MediaType.GAME -> searchIgdb(query, keys)
            MediaType.BOOK -> searchOpenLibrary(query)
            MediaType.OTHER -> emptyList()
        }
    }

    private suspend fun searchTmdb(
        query: String,
        type: MediaType,
        keys: UserApiKeys
    ): List<OnlineSearchResult> {
        if (!keys.hasTmdbKey) return emptyList()
        val targetMediaType = if (type == MediaType.MOVIE) "movie" else "tv"

        return tmdbApi.searchMulti(apiKey = keys.tmdbApiKey, query = query).results
            .filter { it.media_type == targetMediaType }
            .map { item ->
                OnlineSearchResult(
                    externalId = item.id.toString(),
                    title = item.title ?: item.name ?: "Unknown",
                    year = (item.release_date ?: item.first_air_date)?.take(4),
                    type = type,
                    description = item.overview ?: "",
                    genres = emptyList(),
                    posterUrl = item.poster_path?.let { "https://image.tmdb.org/t/p/w500$it" }
                )
            }
    }

    private suspend fun searchIgdb(
        query: String,
        keys: UserApiKeys
    ): List<OnlineSearchResult> {
        if (!keys.hasIgdbKeys) return emptyList()

        val now = System.currentTimeMillis()
        val validToken = if (keys.igdbAccessToken.isNotBlank() && keys.igdbTokenExpiresAt > now + 60_000) {
            keys.igdbAccessToken
        } else {
            val response = twitchAuthApi.getAccessToken(
                clientId = keys.igdbClientId,
                clientSecret = keys.igdbClientSecret
            )
            val expiresAt = now + (response.expires_in * 1000L)
            apiKeysPreferences.saveIgdbToken(response.access_token, expiresAt)
            response.access_token
        }

        val sanitizedQuery = query.replace("\"", "\\\"")
        val apicalypseQuery = """
            search "$sanitizedQuery";
            fields name, summary, first_release_date, cover.image_id, genres.name;
            limit 20;
        """.trimIndent()

        val body = apicalypseQuery.toRequestBody("text/plain".toMediaType())

        return igdbApi.searchGames(
            clientId = keys.igdbClientId,
            authorization = "Bearer $validToken",
            queryBody = body
        ).map { game ->
            val releaseYear = game.first_release_date?.let { timestampSeconds ->
                Instant.ofEpochSecond(timestampSeconds)
                    .atZone(ZoneId.systemDefault())
                    .year
                    .toString()
            }

            OnlineSearchResult(
                externalId = game.id.toString(),
                title = game.name,
                year = releaseYear,
                type = MediaType.GAME,
                description = game.summary ?: "",
                genres = game.genres?.map { it.name } ?: emptyList(),
                posterUrl = game.cover?.image_id?.let { imageId ->
                    "https://images.igdb.com/igdb/image/upload/t_cover_big/$imageId.jpg"
                }
            )
        }
    }

    private suspend fun searchOpenLibrary(query: String): List<OnlineSearchResult> {
        return openLibraryApi.searchBooks(query).docs.map { doc ->
            OnlineSearchResult(
                externalId = doc.key,
                title = doc.title,
                year = doc.first_publish_year?.toString(),
                type = MediaType.BOOK,
                description = "",
                genres = doc.subject?.take(3) ?: emptyList(),
                posterUrl = doc.cover_i?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
            )
        }
    }
}