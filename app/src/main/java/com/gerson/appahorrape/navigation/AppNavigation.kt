package com.gerson.appahorrape.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gerson.appahorrape.data.model.HomeCategoryShortcut
import androidx.navigation.compose.rememberNavController
import com.gerson.appahorrape.ui.screens.auth.LoginScreen
import com.gerson.appahorrape.ui.screens.categories.CategoryProductsScreen
import com.gerson.appahorrape.ui.screens.auth.RegisterScreen
import com.gerson.appahorrape.ui.screens.categories.CategoriesScreen
import com.gerson.appahorrape.ui.screens.favorites.FavoritesScreen
import com.gerson.appahorrape.ui.screens.home.HomeScreen
import com.gerson.appahorrape.ui.screens.map.MapScreen
import com.gerson.appahorrape.ui.screens.profile.HistoryScreen
import com.gerson.appahorrape.ui.screens.profile.MyDataScreen
import com.gerson.appahorrape.ui.screens.profile.NotificationsScreen
import com.gerson.appahorrape.ui.screens.profile.ProfileScreen
import com.gerson.appahorrape.ui.screens.profile.SecurityScreen
import com.gerson.appahorrape.ui.screens.profile.SupportScreen
import com.gerson.appahorrape.ui.screens.splash.LoadingScreen
import com.gerson.appahorrape.viewmodel.SearchViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val searchViewModel: SearchViewModel = viewModel()
    val searchResults by searchViewModel.results.collectAsState()
    val currentQuery by searchViewModel.currentQuery.collectAsState()
    val userCoordinates by searchViewModel.userCoordinates.collectAsState()

    var searchResetKey by remember { mutableIntStateOf(0) }

    fun goToBottomItem(item: BottomNavItem) {
        if (item.route == Routes.HOME || item.route == Routes.PROFILE) {
            navController.navigate(item.route) {
                launchSingleTop = true
                restoreState = false

                popUpTo(Routes.HOME) {
                    saveState = false
                }
            }

            if (item.route == Routes.HOME) {
                searchViewModel.clearResults()
                searchViewModel.clearMessage()
                searchResetKey++
            }

            return
        }

        navController.navigate(item.route) {
            launchSingleTop = true
            restoreState = true

            popUpTo(Routes.HOME) {
                saveState = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.LOADING) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.LOADING) {
            LoadingScreen(
                onLoadingFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOADING) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.LOGOUT_LOADING) {
            LoadingScreen(
                onLoadingFinished = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGOUT_LOADING) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                resetSearchKey = searchResetKey,
                onArrowClick = {
                    navController.navigate(Routes.CATEGORIES)
                },
                onCategoryClick = { category ->
                    navController.navigate(Routes.categoryProducts(category.id))
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                },
                onSearchResults = {
                    navController.navigate(Routes.MAP)
                },
                onProfileClick = {
                    navController.navigate(Routes.MY_DATA)
                },
                searchViewModel = searchViewModel
            )
        }

        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCategoryClick = { category ->
                    navController.navigate(Routes.categoryProducts(category.id))
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(
            route = Routes.CATEGORY_PRODUCTS,
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val category = HomeCategoryShortcut.fromId(
                backStackEntry.arguments?.getString("categoryId")
            )

            CategoryProductsScreen(
                category = category,
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.MAP) {
            MapScreen(
                productName = currentQuery,
                results = searchResults,
                userCoordinates = userCoordinates,
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                },
                onMyDataClick = {
                    navController.navigate(Routes.MY_DATA)
                },
                onHistoryClick = {
                    navController.navigate(Routes.HISTORY)
                },
                onSecurityClick = {
                    navController.navigate(Routes.SECURITY)
                },
                onHelpClick = {
                    navController.navigate(Routes.SUPPORT)
                },
                onNotificationsClick = {
                    navController.navigate(Routes.NOTIFICATIONS)
                },
                onLogoutClick = {
                    navController.navigate(Routes.LOGOUT_LOADING) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.MY_DATA) {
            MyDataScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.SECURITY) {
            SecurityScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                },
                onPasswordChanged = {
                    navController.navigate(Routes.LOGOUT_LOADING) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.SUPPORT) {
            SupportScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                }
            )
        }
    }
}
