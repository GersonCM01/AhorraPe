package com.gerson.appahorrape.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductSearchResult(
    @SerialName("store_product_id")
    val storeProductId: String,

    @SerialName("product_id")
    val productId: String,

    @SerialName("product_name")
    val productName: String,

    val brand: String? = null,

    @SerialName("store_id")
    val storeId: String,

    @SerialName("store_name")
    val storeName: String,

    @SerialName("address_text")
    val addressText: String? = null,

    val price: Double,

    val stock: Int,

    @SerialName("image_url")
    val imageUrl: String? = null,

    val latitude: Double,

    val longitude: Double,

    @SerialName("distance_km")
    val distanceKm: Double
)
