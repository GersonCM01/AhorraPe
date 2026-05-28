package com.gerson.appahorrape.data.local

import android.content.Context
import android.content.SharedPreferences
import com.gerson.appahorrape.data.model.FavoriteProduct
import com.gerson.appahorrape.data.model.ProductSearchResult
import com.gerson.appahorrape.data.model.SearchHistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

object ProductCollectionStore {

    private const val MAX_HISTORY_ITEMS = 30
    private const val PREFERENCES_NAME = "ahorrape_product_collections"
    private const val HISTORY_KEY = "search_history"
    private const val FAVORITES_KEY = "favorites"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private var preferences: SharedPreferences? = null

    private val _history = MutableStateFlow<List<SearchHistoryItem>>(emptyList())
    val history: StateFlow<List<SearchHistoryItem>> = _history.asStateFlow()

    private val _favorites = MutableStateFlow<List<FavoriteProduct>>(emptyList())
    val favorites: StateFlow<List<FavoriteProduct>> = _favorites.asStateFlow()

    fun initialize(context: Context) {
        if (preferences != null) return

        preferences = context.applicationContext.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

        _history.value = loadList(HISTORY_KEY)
        _favorites.value = loadList(FAVORITES_KEY)
    }

    fun addSuccessfulSearch(results: List<ProductSearchResult>) {
        if (results.isEmpty()) return

        val bestResult = results.minBy { it.price }
        val item = SearchHistoryItem(
            productId = bestResult.productId,
            productName = bestResult.productName,
            brand = bestResult.brand,
            imageUrl = bestResult.imageUrl,
            bestPrice = bestResult.price,
            storeName = bestResult.storeName,
            searchedAtMillis = System.currentTimeMillis()
        )

        _history.value = buildList {
            add(item)
            addAll(_history.value.filterNot { it.productId == item.productId })
        }.take(MAX_HISTORY_ITEMS)

        saveHistory()
    }

    fun toggleFavorite(item: SearchHistoryItem) {
        val favorite = FavoriteProduct(
            productId = item.productId,
            productName = item.productName,
            brand = item.brand,
            imageUrl = item.imageUrl,
            bestPrice = item.bestPrice,
            storeName = item.storeName,
            addedAtMillis = System.currentTimeMillis()
        )

        toggleFavorite(favorite)
    }

    fun toggleFavorite(item: FavoriteProduct) {
        val exists = _favorites.value.any { it.productId == item.productId }

        _favorites.value = if (exists) {
            _favorites.value.filterNot { it.productId == item.productId }
        } else {
            listOf(item.copy(addedAtMillis = System.currentTimeMillis())) + _favorites.value
        }

        saveFavorites()
    }

    fun isFavorite(productId: String): Boolean {
        return _favorites.value.any { it.productId == productId }
    }

    private inline fun <reified T> loadList(key: String): List<T> {
        val rawValue = preferences
            ?.getString(key, null)
            .orEmpty()

        if (rawValue.isBlank()) return emptyList()

        return runCatching {
            json.decodeFromString<List<T>>(rawValue)
        }.getOrDefault(emptyList())
    }

    private fun saveHistory() {
        preferences
            ?.edit()
            ?.putString(HISTORY_KEY, json.encodeToString(_history.value))
            ?.apply()
    }

    private fun saveFavorites() {
        preferences
            ?.edit()
            ?.putString(FAVORITES_KEY, json.encodeToString(_favorites.value))
            ?.apply()
    }
}
