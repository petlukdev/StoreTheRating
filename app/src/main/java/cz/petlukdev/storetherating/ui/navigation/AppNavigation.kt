package cz.petlukdev.storetherating.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cz.petlukdev.storetherating.data.repository.MediaRepository
import cz.petlukdev.storetherating.ui.add_edit.AddEditScreen
import cz.petlukdev.storetherating.ui.add_edit.AddEditViewModel
import cz.petlukdev.storetherating.ui.detail.MediaDetailScreen
import cz.petlukdev.storetherating.ui.detail.MediaDetailViewModel
import cz.petlukdev.storetherating.ui.list.MediaListScreen
import cz.petlukdev.storetherating.ui.list.MediaListViewModel
import cz.petlukdev.storetherating.ui.theme.ThemeMode

@Composable
fun AppNavigation(
    repository: MediaRepository,
    currentThemeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list",
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable("list") {
            val listViewModel = viewModel<MediaListViewModel>(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return MediaListViewModel(repository) as T
                    }
                }
            )

            MediaListScreen(
                viewModel = listViewModel,
                navigateToDetail = { id -> navController.navigateSafely("detail/$id") },
                navigateToAdd = { navController.navigateSafely("add") },
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange
            )
        }

        composable("add") {
            val addViewModel = viewModel<AddEditViewModel>(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AddEditViewModel(repository, mediaId = null) as T
                    }
                }
            )

            AddEditScreen(
                viewModel = addViewModel,
                onNavigateBack = { navController.popBackStackSafely() }
            )
        }

        composable(
            route = "detail/{mediaId}",
            arguments = listOf(navArgument("mediaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: return@composable

            val detailViewModel = viewModel<MediaDetailViewModel>(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return MediaDetailViewModel(repository, mediaId) as T
                    }
                }
            )

            MediaDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStackSafely() },
                onNavigateToEdit = { id -> navController.navigateSafely("edit/$id") }
            )
        }

        composable(
            route = "edit/{mediaId}",
            arguments = listOf(navArgument("mediaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getInt("mediaId")

            val editViewModel = viewModel<AddEditViewModel>(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AddEditViewModel(repository, mediaId = mediaId) as T
                    }
                }
            )

            AddEditScreen(
                viewModel = editViewModel,
                onNavigateBack = { navController.popBackStackSafely() }
            )
        }
    }
}

fun NavHostController.navigateSafely(route: String) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        navigate(route) {
            launchSingleTop = true
        }
    }
}

fun NavHostController.popBackStackSafely() {
    if (
        currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED &&
        previousBackStackEntry != null
    ) {
        popBackStack()
    }
}