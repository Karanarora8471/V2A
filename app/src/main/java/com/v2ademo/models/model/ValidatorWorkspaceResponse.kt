package com.v2ademo.models.model

data class ValidatorWorkspaceResponse(
    val `data`: ValidatorWorkspaceData,
    val message: String,
    val time: String
)
data class ValidatorWorkspaceData(
    val count: Int,
    val currentPage: Int,
    val orders: List<ValidatorWorkspaceOrder>,
    val totalPages: Int
)
data class ValidatorWorkspaceOrder(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val order: ValidatorWorkspaceOrderData,
    val status: String,
    val updatedAt: String,
    val validator: String
)
data class ValidatorWorkspaceOrderData(
    val __v: Int,
    val _id: String,
    val address: String,
    val bidDurationDays: Int,
    val bidEndsAt: String,
    val bidExpireTime: String,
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
    val images: List<String?>,
    val location: ValidatorWorkspaceLocation,
    val name: String,
    val paymentAt: Any,
    val paymentDeadline: Any,
    val paymentId: Any,
    val paymentLink: Any,
    val paymentMethod: Any,
    val paymentReferenceId: Any,
    val paymentStatus: Any,
    val price: Int,
    val priceValidation: String,
    val product: ProductXX,
    val sellerId: String,
    val status: String,
    val updatedAt: String,
    val validationExpireTime: String,
    val validationImages: List<String?>,
    val validationOtp: String,
    val validationtime: String,
    val validatorComments: String,
    val validatorId: String
)
data class ValidatorWorkspaceLocation(
    val coordinates: List<Double>,
    val type: String
)
data class ProductXX(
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