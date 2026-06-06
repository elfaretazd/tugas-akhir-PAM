package com.example.shopind.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.shopind.data.repository.AuthRepository
import com.example.shopind.ui.auth.AuthScreen
import com.example.shopind.ui.detail.DetailScreen
import com.example.shopind.ui.form.FormScreen
import com.example.shopind.ui.home.HomeScreen
import com.example.shopind.ui.profile.ProfileScreen

@Composable
fun NavGraph(navController: NavHostController) {
    val authRepo = remember { AuthRepository() }
    val start = if (authRepo.isLoggedIn()) Screen.Home.route else Screen.Auth.route

    NavHost(navController = navController, startDestination = start) {
        composable(Screen.Auth.route) {
            AuthScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) {
            DetailScreen(navController, it.arguments?.getString("itemId") ?: "")
        }
        composable(
            route = Screen.Form.route,
            arguments = listOf(navArgument("itemId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            FormScreen(navController, it.arguments?.getString("itemId"))
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
    }
}
