package com.ollainteligente.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ollainteligente.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Ollas : Screen("ollas")
    object Recetas : Screen("recetas")
    object Planificacion : Screen("planificacion")
    object Tips : Screen("tips")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Ollas.route) {
            OllasScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recetas.route) {
            RecetasScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Planificacion.route) {
            PlanificacionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Tips.route) {
            TipsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}