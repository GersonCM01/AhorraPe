package com.gerson.appahorrape.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LOADING = "loading"
    const val LOGOUT_LOADING = "logout_loading"

    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val CATEGORY_PRODUCTS = "category_products/{categoryId}"
    const val MAP = "map"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"

    const val MY_DATA = "my_data"
    const val HISTORY = "history"
    const val SECURITY = "security"
    const val SUPPORT = "support"
    const val NOTIFICATIONS = "notifications"

    fun categoryProducts(categoryId: String): String {
        return "category_products/$categoryId"
    }
}
