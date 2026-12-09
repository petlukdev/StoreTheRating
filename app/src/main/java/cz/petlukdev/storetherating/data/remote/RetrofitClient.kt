package cz.petlukdev.storetherating.data.remote

import cz.petlukdev.storetherating.data.remote.api.IgdbApi
import cz.petlukdev.storetherating.data.remote.api.OpenLibraryApi
import cz.petlukdev.storetherating.data.remote.api.TmdbApi
import cz.petlukdev.storetherating.data.remote.api.TwitchAuthApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val tmdbApi: TmdbApi by lazy {
        createRetrofit("https://api.themoviedb.org/3/").create(TmdbApi::class.java)
    }

    val twitchAuthApi: TwitchAuthApi by lazy {
        createRetrofit("https://id.twitch.tv/").create(TwitchAuthApi::class.java)
    }

    val igdbApi: IgdbApi by lazy {
        createRetrofit("https://api.igdb.com/v4/").create(IgdbApi::class.java)
    }

    val openLibraryApi: OpenLibraryApi by lazy {
        createRetrofit("https://openlibrary.org/").create(OpenLibraryApi::class.java)
    }
}