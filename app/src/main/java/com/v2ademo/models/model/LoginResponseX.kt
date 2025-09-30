package com.v2ademo.models.model

data class LoginResponseX(
    val `data`: com.v2ademo.models.model.LoginResponseData,
    val message: String,
    val time: String
)
data class LoginResponseData(
    val user: com.v2ademo.models.model.UserXXXX
)
data class UserXXXX(
    val __v: Int,
    val _id: String,
    val address: Any,
    val bankAccountId: Any,
    val contactId: Any,
    val countryCode: String,
    val createdAt: String,
    val currentRole: String,
    val enabled: Boolean,
    val fullName: String,
    val isoCode: Any,
    val kycStatus: String,
    val location: com.v2ademo.models.model.LoginResponseLocation,
    val phone: String,
    val profileImage: Any,
    val role: List<String>,
    val status: String,
    val updatedAt: String,
    val user: com.v2ademo.models.model.UserXXXXX,
    val validator: com.v2ademo.models.model.LoginResponseValidator
)
data class LoginResponseLocation(
    val coordinates: List<Double>,
    val type: String
)
data class UserXXXXX(
    val deviceType: String,
    val earning: Int,
    val fcmToken: String,
    val notificationCount: Int,
    val rating: Int
)
data class LoginResponseValidator(
    val deviceType: Any,
    val earning: Int,
    val fcmToken: Any,
    val notificationCount: Int,
    val rating: Int
)