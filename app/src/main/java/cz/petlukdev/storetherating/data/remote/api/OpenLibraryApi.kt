package cz.petlukdev.storetherating.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
        @Query("fields") fields: String = "key,title,author_name,first_publish_year,cover_i,subject,first_sentence,publisher"
    ): OpenLibraryResponse
}

data class OpenLibraryResponse(val docs: List<OpenLibraryDoc> = emptyList())

data class OpenLibraryDoc(
    val key: String,
    val title: String,
    val author_name: List<String>?,
    val first_publish_year: Int?,
    val cover_i: Int?,
    val subject: List<String>?,
    val first_sentence: List<String>?,
    val publisher: List<String>?
)