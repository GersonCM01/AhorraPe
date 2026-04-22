package com.gerson.appahorrape.navigation

import androidx.annotation.DrawableRes
import com.gerson.appahorrape.R

sealed class BottomNavItem(
    val route: String,
    val title: String,
    @DrawableRes val iconRes: Int
) {
    data object Search : BottomNavItem(
        route = "search",
        title = "Buscar",
        iconRes = R.drawable.ic_search_24
    )

    data object Map : BottomNavItem(
        route = "map",
        title = "Mapa",
        iconRes = R.drawable.ic_map_24
    )

    data object Favorites : BottomNavItem(
        route = "favorites",
        title = "Favoritos",
        iconRes = R.drawable.ic_favorite_24
    )

    data object Profile : BottomNavItem(
        route = "profile",
        title = "Perfil",
        iconRes = R.drawable.ic_person_24
    )
}