package com.gerson.appahorrape.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gerson.appahorrape.ui.screens.auth.LoginScreen
import com.gerson.appahorrape.ui.screens.auth.RegisterScreen
import com.gerson.appahorrape.ui.screens.categories.CategoriesScreen
import com.gerson.appahorrape.ui.screens.home.HomeScreen
import com.gerson.appahorrape.ui.screens.profile.MyDataScreen
import com.gerson.appahorrape.ui.screens.profile.NotificationsScreen
import com.gerson.appahorrape.ui.screens.profile.ProfileScreen
import com.gerson.appahorrape.ui.screens.profile.SecurityScreen
import com.gerson.appahorrape.ui.screens.profile.SupportScreen
import com.gerson.appahorrape.ui.screens.splash.LoadingScreen
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnSurface

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    fun goToBottomItem(item: BottomNavItem) {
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
                onArrowClick = {
                    navController.navigate(Routes.CATEGORIES)
                },
                onBottomItemClick = { item ->
                    goToBottomItem(item)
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

        composable(Routes.MAP) {
            TemporaryScreen(text = "Mapa")
        }

        composable(Routes.FAVORITES) {
            TemporaryScreen(text = "Favoritos")
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBottomItemClick = { item ->
                    goToBottomItem(item)
                },
                onMyDataClick = {
                    navController.navigate(Routes.MY_DATA)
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

@Composable
private fun TemporaryScreen(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = OnSurface
        )
    }
}