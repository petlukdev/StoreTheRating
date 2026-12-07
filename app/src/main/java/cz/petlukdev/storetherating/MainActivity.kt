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
import cz.petlukdev.storetherating.data.local.AppDatabase
import cz.petlukdev.storetherating.data.local.ThemePreferences
import cz.petlukdev.storetherating.data.repository.MediaRepository
import cz.petlukdev.storetherating.ui.navigation.AppNavigation
import cz.petlukdev.storetherating.ui.theme.StoreTheRatingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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

            StoreTheRatingTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavigation(
                        repository = repository,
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
