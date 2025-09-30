package com.v2ademo.models.model

data class MarketPlaceResponse(
    val `data`: com.v2ademo.models.model.MarketPlaceOrder,
    val message: String,
    val time: String
)
data class MarketPlaceOrder(
    val count: Int,
    val currentPage: Int,
    val orders: List<com.v2ademo.models.model.Order>,
    val totalPages: Int
)


data class Order(
    val __v: Int,
    val _id: String,
    val address: String,
    val bidDurationDays: Int,
    val bidEndsAt: String,
    val bidExpireTime: String,
    val bidPrice: Int,
    val buyerId: Any,
    val categoryId: String,
    val createdAt: String,
    val deliveryAt: Any,
    val deliveryOTP: Int,
    val description: String,
    val distance: Double,
    val enabled: Boolean,
    val extendCount: Int,
    val history: Any,
    val images: List<Any?>,
    val location: com.v2ademo.models.model.LocationModel,
    val name: String,
    val paymentAt: String,
    val paymentDeadline: String,
    val paymentId: Any,
    val paymentLink: String,
    val paymentMethod: String,
    val paymentReferenceId: String,
    val paymentStatus: String,
    val price: Int,
    val priceValidation: String,
    val product: com.v2ademo.models.model.ProductModel,
    val seller: com.v2ademo.models.model.SellerModel,
    val sellerId: String,
    val status: String,
    val updatedAt: String,
    val validationExpireTime: String,
    val validationImages: List<String>,
    val validationOtp: String,
    val validationtime: String,
    val validatorComments: String,
    val validatorId: String
)
data class SellerModel(
    val _id: String,
    val fullName: String
)
data class LocationModel(
    val coordinates: List<Double>,
    val type: String
)
data class ProductModel(
    val __v: Int,
    val _id: String,
    val address: String,
    val category: com.v2ademo.models.model.MarketPlaceCategory,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: List<String>,
    val location: com.v2ademo.models.model.LocationModel,
    val name: String,
    val price: Int,
    val status: String,
    val updatedAt: String
)
data class MarketPlaceCategory(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val name: String,
    val updatedAt: String
)