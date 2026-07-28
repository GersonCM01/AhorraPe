package com.gerson.appahorrape.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerson.appahorrape.data.model.HomeCategoryShortcut
import com.gerson.appahorrape.data.model.ProductSearchResult
import com.gerson.appahorrape.data.remote.repository.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

data class CategoryProductItem(
    val productName: String,
    val brand: String?,
    val imageUrl: String?
)

data class CategoryProductsUiState(
    val loading: Boolean = false,
    val products: List<CategoryProductItem> = emptyList(),
    val message: String? = null
)

class CategoryProductsViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _uiState = MutableStateFlow(CategoryProductsUiState())
    val uiState: StateFlow<CategoryProductsUiState> = _uiState.asStateFlow()

    fun loadCategoryProducts(
        category: HomeCategoryShortcut,
        latitude: Double,
        longitude: Double
    ) {
        viewModelScope.launch {
            _uiState.value = CategoryProductsUiState(loading = true)

            var failure: Throwable? = null

            val searchResponses = supervisorScope {
                category.searchTerms.distinct().map { term ->
                    async {
                        repository.searchProductsNearby(
                            query = term,
                            latitude = latitude,
                            longitude = longitude,
                            radiusKm = 1.0
                        )
                    }
                }
            }.awaitAll()

            val allResults = searchResponses.flatMap { result ->
                result.getOrElse { error ->
                    failure = error
                    emptyList()
                }
            }

            val uniqueProducts = allResults
                .distinctBy { it.productName.normalizedProductKey() }
                .map {
                    CategoryProductItem(
                        productName = it.productName,
                        brand = it.brand,
                        imageUrl = it.imageUrl
                    )
                }
                .sortedBy { it.productName.lowercase() }

            _uiState.value = when {
                uniqueProducts.isNotEmpty() -> {
                    CategoryProductsUiState(products = uniqueProducts)
                }

                failure != null -> {
                    CategoryProductsUiState(
                        message = "No pude consultar los productos de esta categoria. Intentalo otra vez."
                    )
                }

                else -> {
                    CategoryProductsUiState(
                        message = "No hay productos de esta categoria dentro de 1 km."
                    )
                }
            }
        }
    }

    fun showLocationUnavailableMessage() {
        _uiState.value = CategoryProductsUiState(
            message = "Activa tu ubicacion para ver productos cercanos."
        )
    }

    private fun String.normalizedProductKey(): String {
        return trim()
            .lowercase()
            .replace(Regex("\\s+"), " ")
    }
}
