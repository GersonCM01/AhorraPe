package com.gerson.appahorrape

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.gerson.appahorrape.data.local.ProductCollectionStore
import com.gerson.appahorrape.navigation.AppNavigation
import com.gerson.appahorrape.ui.components.AppPermissionGate
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProductCollectionStore.initialize(applicationContext)
        configureSystemBars()

        setContent {
            AppAhorraPeTheme {
                AppPermissionGate {
                    AppNavigation()
                }
            }
        }
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.WHITE

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }
}
