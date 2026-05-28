package com.gerson.appahorrape.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SearchHistoryItem(
    val productId: String,
    val productName: String,
    val brand: String?,
    val imageUrl: String?,
    val bestPrice: Double,
    val storeName: String,
    val searchedAtMillis: Long
)

