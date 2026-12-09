package cz.petlukdev.storetherating.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.apiKeysDataStore by preferencesDataStore(name = "api_keys_prefs")

data class UserApiKeys(
    val tmdbApiKey: String = "",
    val igdbClientId: String = "",
    val igdbClientSecret: String = "",
    val igdbAccessToken: String = "",
    val igdbTokenExpiresAt: Long = 0L
) {
    val hasTmdbKey: Boolean get() = tmdbApiKey.isNotBlank()
    val hasIgdbKeys: Boolean get() = igdbClientId.isNotBlank() && igdbClientSecret.isNotBlank()
    val hasAnyOnlineSearchEnabled: Boolean get() = hasTmdbKey || hasIgdbKeys
}

class ApiKeysPreferences(private val context: Context) {

    private companion object {
        val TMDB_KEY = stringPreferencesKey("tmdb_api_key")
        val IGDB_CLIENT_ID = stringPreferencesKey("igdb_client_id")
        val IGDB_CLIENT_SECRET = stringPreferencesKey("igdb_client_secret")
        val IGDB_ACCESS_TOKEN = stringPreferencesKey("igdb_access_token")
        val IGDB_TOKEN_EXPIRES_AT = longPreferencesKey("igdb_token_expires_at")
    }

    val apiKeysFlow: Flow<UserApiKeys> = context.apiKeysDataStore.data.map { prefs ->
        UserApiKeys(
            tmdbApiKey = prefs[TMDB_KEY] ?: "",
            igdbClientId = prefs[IGDB_CLIENT_ID] ?: "",
            igdbClientSecret = prefs[IGDB_CLIENT_SECRET] ?: "",
            igdbAccessToken = prefs[IGDB_ACCESS_TOKEN] ?: "",
            igdbTokenExpiresAt = prefs[IGDB_TOKEN_EXPIRES_AT] ?: 0L
        )
    }

    suspend fun saveKeys(tmdbKey: String, igdbClientId: String, igdbClientSecret: String) {
        context.apiKeysDataStore.edit { prefs ->
            prefs[TMDB_KEY] = tmdbKey.trim()
            prefs[IGDB_CLIENT_ID] = igdbClientId.trim()
            prefs[IGDB_CLIENT_SECRET] = igdbClientSecret.trim()
            prefs[IGDB_ACCESS_TOKEN] = ""
            prefs[IGDB_TOKEN_EXPIRES_AT] = 0L
        }
    }

    suspend fun saveIgdbToken(token: String, expiresAtMillis: Long) {
        context.apiKeysDataStore.edit { prefs ->
            prefs[IGDB_ACCESS_TOKEN] = token
            prefs[IGDB_TOKEN_EXPIRES_AT] = expiresAtMillis
        }
    }
}