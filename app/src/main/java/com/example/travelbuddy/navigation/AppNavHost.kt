package com.example.travelbuddy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.travelbuddy.ui.screens.AboutScreen
import com.example.travelbuddy.ui.screens.DetailScreen
import com.example.travelbuddy.ui.screens.ListScreen
import com.example.travelbuddy.ui.state.GuidesViewModel

/** All route names in one place, so nobody has to repeat route strings. */
object Routes {
    const val LIST = "list"
    const val ABOUT = "about"

    const val DETAIL_ARG_ID = "id"
    const val DETAIL = "detail/{$DETAIL_ARG_ID}"

    /** Builds the concrete route for one guide, e.g. "detail/3". */
    fun detail(id: Int) = "detail/$id"
}

/**
 * The navigation graph. The ViewModel is created here, so the list and detail screens
 * share one copy of the downloaded data and one loading/error state.
 */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // Scoped to the Activity: survives rotation, so the API is not called again
    val viewModel: GuidesViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
        modifier = modifier
    ) {
        composable(Routes.LIST) {
            ListScreen(
                uiState = uiState,
                onRetry = viewModel::loadGuides,
                onGuideClick = { id -> navController.navigate(Routes.detail(id)) },
                onAboutClick = { navController.navigate(Routes.ABOUT) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.DETAIL_ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            // Only a primitive Int travels in the route; the screen re-finds the full object
            val id = backStackEntry.arguments?.getInt(Routes.DETAIL_ARG_ID) ?: -1
            DetailScreen(
                guideId = id,
                uiState = uiState,
                onRetry = viewModel::loadGuides,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
