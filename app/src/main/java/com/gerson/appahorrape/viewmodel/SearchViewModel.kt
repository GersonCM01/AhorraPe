package com.gerson.appahorrape.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerson.appahorrape.data.local.ProductCollectionStore
import com.gerson.appahorrape.data.model.ProductSearchResult
import com.gerson.appahorrape.data.remote.repository.ProductRepository
import com.gerson.appahorrape.utils.UserCoordinates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private companion object {
        val SEARCH_RADII_KM = listOf(3.0)
    }

    private val repository = ProductRepository()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _currentQuery = MutableStateFlow("")
    val currentQuery: StateFlow<String> = _currentQuery.asStateFlow()

    private val _results = MutableStateFlow<List<ProductSearchResult>>(emptyList())
    val results: StateFlow<List<ProductSearchResult>> = _results.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _userCoordinates = MutableStateFlow<UserCoordinates?>(null)
    val userCoordinates: StateFlow<UserCoordinates?> = _userCoordinates.asStateFlow()

    fun searchProductNearby(
        query: String,
        latitude: Double,
        longitude: Double
    ) {
        viewModelScope.launch {
            val cleanQuery = query.trim()

            if (cleanQuery.isEmpty()) {
                _message.value = "Ingresa un producto para buscar."
                return@launch
            }

            _loading.value = true
            _message.value = null
            _results.value = emptyList()
            _currentQuery.value = cleanQuery

            _userCoordinates.value = UserCoordinates(
                latitude = latitude,
                longitude = longitude
            )

            var foundProducts = emptyList<ProductSearchResult>()
            var searchFailure: Throwable? = null

            for (radiusKm in SEARCH_RADII_KM) {
                val result = repository.searchProductsNearby(
                    query = cleanQuery,
                    latitude = latitude,
                    longitude = longitude,
                    radiusKm = radiusKm
                )

                result.onSuccess { list ->
                    if (list.isNotEmpty()) {
                        foundProducts = list.sortedBy { it.distanceKm }
                    }
                }.onFailure { error ->
                    searchFailure = error
                }

                if (foundProducts.isNotEmpty() || searchFailure != null) {
                    break
                }
            }

            _loading.value = false

            if (foundProducts.isNotEmpty()) {
                _results.value = foundProducts
                _message.value = null
                ProductCollectionStore.addSuccessfulSearch(foundProducts)
                return@launch
            }

            if (searchFailure != null) {
                _message.value =
                    "No pude consultar las tiendas cercanas. Revisa tu conexión e inténtalo otra vez."
            } else {
                _message.value =
                    "No hay tiendas o productos disponibles dentro de ${SEARCH_RADII_KM.last().toInt()} km de tu area."
            }
        }
    }

    fun showLocationUnavailableMessage() {
        _results.value = emptyList()
        _message.value =
            "No pude obtener tu ubicación. Activa el GPS y acepta el permiso de ubicación para buscar tiendas cercanas."
    }

    fun clearMessage() {
        _message.value = null
    }

    fun clearResults() {
        _results.value = emptyList()
        _currentQuery.value = ""
        _userCoordinates.value = null
    }
}
