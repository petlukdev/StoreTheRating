package cz.petlukdev.storetherating.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): OpenLibraryResponse
}

data class OpenLibraryResponse(val docs: List<OpenLibraryDoc> = emptyList())
data class OpenLibraryDoc(
    val key: String,
    val title: String,
    val first_publish_year: Int?,
    val cover_i: Int?,
    val subject: List<String>?
)