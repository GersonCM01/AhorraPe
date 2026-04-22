package com.gerson.appahorrape.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gerson.appahorrape.ui.screens.categories.CategoriesScreen
import com.gerson.appahorrape.ui.screens.home.HomeScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onArrowClick = {
                    navController.navigate(Routes.CATEGORIES)
                }
            )
        }

        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}