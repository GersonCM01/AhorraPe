package com.gerson.appahorrape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.gerson.appahorrape.navigation.AppNavigation
import com.gerson.appahorrape.ui.screens.auth.LoginScreen
import com.gerson.appahorrape.ui.screens.home.HomeScreen
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppAhorraPeTheme {
                AppNavigation()
            }
        }
    }
}