package com.v2ademo.models.model

data class SignupResponse(
    val `data`: SignUpData,
    val message: String,
    val time: String
)
data class SignUpData(
    val user: com.v2ademo.models.model.UserData
)
data class UserData(
    val __v: Int,
    val _id: String,
    val address: Any,
    val bankAccountId: Any,
    val contactId: Any,
    val countryCode: String,
    val createdAt: String,
    val enabled: Boolean,
    val fullName: String,
    val isoCode: Any,
    val kycStatus: String,
    val location: com.v2ademo.models.model.SignUpResponseLocation,
    val phone: String,
    val profileImage: Any,
    val role: List<Any?>,
    val status: String,
    val updatedAt: String,
    val user: com.v2ademo.models.model.UserXXX,
    val validator: com.v2ademo.models.model.SignupValidator
)
data class UserXXX(
    val deviceType: Any,
    val earning: Int,
    val fcmToken: Any,
    val notificationCount: Int,
    val rating: Int
)
data class SignupValidator(
    val deviceType: Any,
    val earning: Int,
    val fcmToken: Any,
    val notificationCount: Int,
    val rating: Int
)
data class SignUpResponseLocation(
    val coordinates: List<Double>,
    val type: String
)