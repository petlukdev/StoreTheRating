package cz.petlukdev.storetherating.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.petlukdev.storetherating.data.repository.MediaRepository
import cz.petlukdev.storetherating.ui.list.MediaListScreen
import cz.petlukdev.storetherating.ui.list.MediaListViewModel

@Composable
fun AppNavigation(repository: MediaRepository) {
    val navController = rememberNavController()

    val viewModelFactory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MediaListViewModel::class.java)) {
                return MediaListViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            val listViewModel: MediaListViewModel = viewModel(factory = viewModelFactory)
            MediaListScreen(
                viewModel = listViewModel,
                navigateToDetail = { id -> navController.navigate("detail/$id") },
                navigateToAdd = { navController.navigate("add") }
            )
        }
    }
}