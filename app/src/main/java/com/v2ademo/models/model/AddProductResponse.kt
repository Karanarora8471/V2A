package com.v2ademo.models.model

data class AddProductResponse(
    val `data`: AddProductData,
    val message: String,
    val time: String
)
data class AddProductData(
    val __v: Int,
    val _id: String,
    val address: Any,
    val category: String,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: List<Any>,
    val location: AddProductLocation,
    val name: String,
    val price: Int,
    val status: String,
    val updatedAt: String
)
data class AddProductLocation(
    val coordinates: List<Double>,
    val type: String
)