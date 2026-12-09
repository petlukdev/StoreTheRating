package cz.petlukdev.storetherating.data.repository

import cz.petlukdev.storetherating.data.local.ApiKeysPreferences
import cz.petlukdev.storetherating.data.local.UserApiKeys
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.remote.api.IgdbApi
import cz.petlukdev.storetherating.data.remote.api.OpenLibraryApi
import cz.petlukdev.storetherating.data.remote.api.TmdbApi
import cz.petlukdev.storetherating.data.remote.api.TwitchAuthApi
import cz.petlukdev.storetherating.data.remote.model.ApiKeyValidationResult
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

        return when (type) {
            MediaType.MOVIE, MediaType.TV_SHOW -> searchTmdb(query, type, keys)
            MediaType.GAME -> searchIgdb(query, keys)
            MediaType.BOOK -> searchOpenLibrary(query)
            MediaType.OTHER -> emptyList()
        }
    }

    suspend fun validateTmdbKey(apiKey: String): ApiKeyValidationResult {
        val trimmed = apiKey.trim()
        if (trimmed.isBlank()) {
            return ApiKeyValidationResult.Error("Enter TMDB API key first.")
        }
        return try {
            val response = tmdbApi.validateApiKey(trimmed)
            if (response.success) {
                ApiKeyValidationResult.Success("TMDB key is valid.")
            } else {
                ApiKeyValidationResult.Error("Invalid TMDB API key.")
            }
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 401) {
                ApiKeyValidationResult.Error("Invalid TMDB API key (401).")
            } else {
                ApiKeyValidationResult.Error("TMDB server error (${e.code()}).")
            }
        } catch (e: Exception) {
            ApiKeyValidationResult.Error("Connection failed. Check internet.")
        }
    }

    suspend fun validateIgdbKeys(clientId: String, clientSecret: String): ApiKeyValidationResult {
        val trimmedId = clientId.trim()
        val trimmedSecret = clientSecret.trim()
        if (trimmedId.isBlank() || trimmedSecret.isBlank()) {
            return ApiKeyValidationResult.Error("Enter both Client ID and Secret.")
        }
        return try {
            val response = twitchAuthApi.getAccessToken(
                clientId = trimmedId,
                clientSecret = trimmedSecret
            )
            if (response.access_token.isNotBlank()) {
                ApiKeyValidationResult.Success("IGDB credentials are valid.")
            } else {
                ApiKeyValidationResult.Error("Failed to obtain Twitch token.")
            }
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 400 || e.code() == 401 || e.code() == 403) {
                ApiKeyValidationResult.Error("Invalid Client ID or Secret.")
            } else {
                ApiKeyValidationResult.Error("Twitch auth error (${e.code()}).")
            }
        } catch (e: Exception) {
            ApiKeyValidationResult.Error("Connection failed. Check internet.")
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
                    genres = item.genre_ids?.mapNotNull { tmdbGenreMap[it] }?.distinct() ?: emptyList(),
                    thumbnailUrl = item.poster_path?.let { "https://image.tmdb.org/t/p/w185$it" },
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
            fields name, summary, first_release_date, cover.image_id, genres.name, platforms.abbreviation, platforms.name, game_type.type;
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

            val platformsText = game.platforms
                ?.mapNotNull { it.abbreviation ?: it.name }
                ?.take(4)
                ?.joinToString(", ")

            val editionType = game.game_type?.type?.takeIf {
                !it.equals("Main Game", ignoreCase = true)
            }

            val subtitleText = listOfNotNull(
                platformsText?.takeIf { it.isNotBlank() },
                editionType
            ).joinToString(" • ").ifBlank { null }

            OnlineSearchResult(
                externalId = game.id.toString(),
                title = game.name,
                subtitle = subtitleText,
                year = releaseYear,
                type = MediaType.GAME,
                description = game.summary ?: "",
                genres = game.genres?.map { it.name } ?: emptyList(),
                thumbnailUrl = game.cover?.image_id?.let { imageId ->
                    "https://images.igdb.com/igdb/image/upload/t_cover_small/$imageId.jpg"
                },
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
                description = doc.first_sentence?.firstOrNull() ?: "",
                genres = doc.subject
                    ?.filter { it.length in 3..25 && !it.contains(",") }
                    ?.take(4)
                    ?: emptyList(),
                thumbnailUrl = doc.cover_i?.let { "https://covers.openlibrary.org/b/id/$it-S.jpg" },
                posterUrl = doc.cover_i?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
            )
        }
    }

    private val tmdbGenreMap = mapOf(
        28 to "Action", 10759 to "Action",
        12 to "Adventure",
        16 to "Animation",
        35 to "Comedy",
        80 to "Crime",
        99 to "Documentary",
        18 to "Drama",
        10751 to "Family",
        14 to "Fantasy", 10765 to "Sci-Fi",
        36 to "History",
        27 to "Horror",
        10402 to "Music",
        9648 to "Mystery",
        10749 to "Romance",
        878 to "Sci-Fi",
        53 to "Thriller",
        10752 to "War", 10768 to "War",
        37 to "Western"
    )
}