package com.v2ademo.models.model

data class OrderDetailResponse(
    val `data`: OrderData,
    val message: String,
    val time: String
)
data class OrderData(
    val order: OrderDetail
)
data class OrderDetail(
    val __v: Int,
    val _id: String,
    val address: String,
    val bid: Any,
    val bidByMe: Boolean,
    val bidCount: Int,
    val bidDurationDays: Int,
    val bidEndsAt: Any,
    val bidExpireTime: Any,
    val bidPrice: Int,
    val buyerId: Any,
    val categoryId: String,
    val createdAt: String,
    val deliveryAt: Any,
    val category : Category,
    val deliveryOTP: String,
    val description: String,
    val enabled: Boolean,
    val extendCount: Int,
    val history: Any,
    val historyChain: List<Any?>,
    val images: List<String?>,
    val location: Location,
    val name: String,
    val paymentAt: Any,
    val paymentDeadline: String,
    val paymentId: Any,
    val paymentLink: Any,
    val paymentMethod: Any,
    val paymentReferenceId: Any,
    val paymentStatus: Any,
    val price: Int,
    val priceValidation: Any,
    val product: ProductX,
    val remainingBidExtendDays: Int,
    val sellerId: SellerId,
    val status: String,
    val updatedAt: String,
    val validationExpireTime: String,
    val validationImages: ArrayList<String>?,
    val validationOtp: String,
    val validationtime: Any,
    val validatorComments: String,
    val validatorId: ValidatorId
)
data class ValidatorId(
    val _id: String,
    val fullName: String,
    val phone: String,
    val profileImage: String,
    val validator: Validator
)
data class SellerId(
    val _id: String,
    val address: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val profileImage: String
)
data class ProductX(
    val __v: Int,
    val _id: String,
    val address: String,
    val category: Category,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: ArrayList<String>?=null,
    val location: Location,
    val name: String,
    val price: Int,
    val status: String,
    val updatedAt: String
)