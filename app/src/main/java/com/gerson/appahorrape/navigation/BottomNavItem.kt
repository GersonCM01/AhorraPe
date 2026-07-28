package com.gerson.appahorrape.navigation

import androidx.annotation.DrawableRes
import com.gerson.appahorrape.R

sealed class BottomNavItem(
    val route: String,
    val title: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val selectedIconRes: Int = iconRes
) {
    data object Search : BottomNavItem(
        route = Routes.HOME,
        title = "Buscar",
        iconRes = R.drawable.ic_search_24
    )

    data object Map : BottomNavItem(
        route = Routes.MAP,
        title = "Mapa",
        iconRes = R.drawable.ic_map_24
    )

    data object Favorites : BottomNavItem(
        route = Routes.FAVORITES,
        title = "Favoritos",
        iconRes = R.drawable.ic_favorite_24,
        selectedIconRes = R.drawable.ic_favorite_filled_24
    )

    data object Profile : BottomNavItem(
        route = Routes.PROFILE,
        title = "Perfil",
        iconRes = R.drawable.ic_person_24
    )
}
