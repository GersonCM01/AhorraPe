package com.gerson.appahorrape.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerson.appahorrape.data.remote.repository.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoriesSearchUiState(
    val loading: Boolean = false,
    val products: List<CategoryProductItem> = emptyList(),
    val message: String? = null
)

class CategoriesSearchViewModel : ViewModel() {

    private val repository = ProductRepository()
    private var searchJob: Job? = null

    private val _uiState = MutableStateFlow(CategoriesSearchUiState())
    val uiState: StateFlow<CategoriesSearchUiState> = _uiState.asStateFlow()

    fun searchProduct(
        query: String,
        latitude: Double,
        longitude: Double
    ) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val cleanQuery = query.trim()

            if (cleanQuery.length < 2) {
                clear()
                return@launch
            }

            _uiState.value = CategoriesSearchUiState(loading = true)

            val result = repository.searchProductsNearby(
                query = cleanQuery,
                latitude = latitude,
                longitude = longitude,
                radiusKm = 1.0
            )

            _uiState.value = result.fold(
                onSuccess = { products ->
                    val uniqueProducts = products
                        .distinctBy { it.productName.normalizedProductKey() }
                        .map {
                            CategoryProductItem(
                                productName = it.productName,
                                brand = it.brand,
                                imageUrl = it.imageUrl
                            )
                        }
                        .sortedBy { it.productName.lowercase() }

                    if (uniqueProducts.isEmpty()) {
                        CategoriesSearchUiState(
                            message = "No encontre productos con ese nombre."
                        )
                    } else {
                        CategoriesSearchUiState(products = uniqueProducts)
                    }
                },
                onFailure = {
                    CategoriesSearchUiState(
                        message = "No pude consultar los productos. Intentalo otra vez."
                    )
                }
            )
        }
    }

    fun showLocationUnavailableMessage() {
        _uiState.value = CategoriesSearchUiState(
            message = "Activa tu ubicacion para buscar productos cercanos."
        )
    }

    fun clear() {
        searchJob?.cancel()
        _uiState.value = CategoriesSearchUiState()
    }

    private fun String.normalizedProductKey(): String {
        return trim()
            .lowercase()
            .replace(Regex("\\s+"), " ")
    }
}
