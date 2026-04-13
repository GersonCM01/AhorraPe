package com.gerson.appahorrape.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gerson.appahorrape.ui.screens.auth.LoginScreen
import com.gerson.appahorrape.ui.screens.auth.RegisterScreen
import com.gerson.appahorrape.ui.screens.favorites.FavoritesScreen
import com.gerson.appahorrape.ui.screens.home.HomeScreen
import com.gerson.appahorrape.ui.screens.map.MapScreen
import com.gerson.appahorrape.ui.screens.profile.ProfileScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClick = { navController.navigate(Routes.HOME) },
                onRegisterClick = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(Routes.HOME) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen()
        }

        composable(Routes.MAP) {
            MapScreen()
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen()
        }

        composable(Routes.PROFILE) {
            ProfileScreen()
        }
    }
}