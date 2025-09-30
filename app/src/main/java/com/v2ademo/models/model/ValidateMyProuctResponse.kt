package com.v2ademo.models.model

data class ValidateMyProductResponse(
    val `data`: ValidateMyProductData,
    val message: String,
    val time: String
)
data class ValidateMyProductData(
    val order: ValidatorMyProductOrder
)
data class ValidatorMyProductOrder(
    val __v: Int,
    val _id: String,
    val address: String,
    val bidDurationDays: Int,
    val bidEndsAt: Any,
    val bidExpireTime: Any,
    val bidPrice: Any,
    val buyerId: Any,
    val categoryId: String,
    val createdAt: String,
    val deliveryAt: Any,
    val deliveryOTP: Any,
    val description: String,
    val enabled: Boolean,
    val extendCount: Int,
    val history: Any,
    val images: List<Any?>,
    val location: LocationXXX,
    val name: String,
    val paymentAt: Any,
    val paymentDeadline: Any,
    val paymentId: Any,
    val paymentLink: Any,
    val paymentMethod: Any,
    val paymentReferenceId: Any,
    val paymentStatus: Any,
    val price: Int,
    val priceValidation: Any,
    val product: ValidatorMyProduct,
    val sellerId: String,
    val status: String,
    val updatedAt: String,
    val validationExpireTime: String,
    val validationImages: List<Any?>,
    val validationOtp: String,
    val validationtime: Any,
    val validatorComments: Any,
    val validatorId: String
)
data class LocationXXX(
    val coordinates: List<Double>,
    val type: String
)

data class ValidatorMyProduct(
    val __v: Int,
    val _id: String,
    val address: String,
    val category: String,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: List<String>,
    val location: LocationXXX,
    val name: String,
    val price: Int,
    val status: String,
    val updatedAt: String
)