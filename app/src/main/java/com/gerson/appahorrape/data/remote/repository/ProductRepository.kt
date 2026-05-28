package com.gerson.appahorrape.data.remote.repository

import android.util.Log
import com.gerson.appahorrape.data.model.ProductSearchResult
import com.gerson.appahorrape.di.AppModule
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class ProductRepository {

    private companion object {
        const val TAG = "ProductRepository"
    }

    suspend fun searchProductsNearby(
        query: String,
        latitude: Double,
        longitude: Double,
        radiusKm: Double = 3.0
    ): Result<List<ProductSearchResult>> {
        return try {
            val params = buildJsonObject {
                put("p_query", JsonPrimitive(query.trim()))
                put("p_lat", JsonPrimitive(latitude))
                put("p_lng", JsonPrimitive(longitude))
                put("p_radius_km", JsonPrimitive(radiusKm))
            }

            val results = AppModule.supabase
                .postgrest
                .rpc(
                    function = "search_products_nearby",
                    parameters = params
                )
                .decodeList<ProductSearchResult>()

            Result.success(results)
        } catch (e: Exception) {
            Log.e(TAG, "Error searching nearby products", e)
            Result.failure(e)
        }
    }
}
