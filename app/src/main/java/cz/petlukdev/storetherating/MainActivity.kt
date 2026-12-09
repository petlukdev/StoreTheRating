package cz.petlukdev.storetherating

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.room.Room
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import cz.petlukdev.storetherating.data.local.ApiKeysPreferences
import cz.petlukdev.storetherating.data.local.AppDatabase
import cz.petlukdev.storetherating.data.local.ThemePreferences
import cz.petlukdev.storetherating.data.remote.RetrofitClient
import cz.petlukdev.storetherating.data.repository.MediaRepository
import cz.petlukdev.storetherating.data.repository.OnlineSearchRepository
import cz.petlukdev.storetherating.ui.navigation.AppNavigation
import cz.petlukdev.storetherating.ui.theme.StoreTheRatingTheme
import okio.Path.Companion.toOkioPath

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .memoryCache {
                    MemoryCache.Builder()
                        .maxSizePercent(context, 0.25)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(context.cacheDir.resolve("coil_image_cache").toOkioPath())
                        .maxSizeBytes(50L * 1024 * 1024)
                        .build()
                }
                .build()
        }

        val database = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "StoreTheRating_DB"
            ).addMigrations(AppDatabase.MIGRATION_2_3)
             .fallbackToDestructiveMigration(false)
             .build()
        val repository = MediaRepository(database.mediaDao())

        enableEdgeToEdge()
        setContent {
            val themePreferences = remember { ThemePreferences(applicationContext) }
            val themeMode by themePreferences.themeMode.collectAsState()

            val apiKeysPreferences = remember { ApiKeysPreferences(applicationContext) }
            val onlineSearchRepository = remember {
                OnlineSearchRepository(
                    apiKeysPreferences = apiKeysPreferences,
                    tmdbApi = RetrofitClient.tmdbApi,
                    twitchAuthApi = RetrofitClient.twitchAuthApi,
                    igdbApi = RetrofitClient.igdbApi,
                    openLibraryApi = RetrofitClient.openLibraryApi
                )
            }

            StoreTheRatingTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavigation(
                        repository = repository,
                        apiKeysPreferences = apiKeysPreferences,
                        onlineSearchRepository = onlineSearchRepository,
                        currentThemeMode = themeMode,
                        onThemeModeChange = { newMode ->
                            themePreferences.setThemeMode(newMode)
                        }
                    )
                }
            }
        }
    }
}
