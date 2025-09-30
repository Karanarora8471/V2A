package com.v2ademo.models.model

data class LoginResponse(
    val `data`: com.v2ademo.models.model.LoginData,
    val message: String,
    val time: String
)
data class LoginData(
    val user: com.v2ademo.models.model.LoginUser
)
data class LoginUser(
    val __v: Int,
    val _id: String,
    val address: Any,
    val bankAccountId: String,
    val contactId: String,
    val countryCode: String,
    val createdAt: String,
    val currentRole: String,
    val email: String,
    val enabled: Boolean,
    val fullName: String? = null,
    val isoCode: Any,
    val kycStatus: String,
    val location: com.v2ademo.models.model.LoginLocation,
    val phone: String,
    val profileImage: Any,
    val role: List<String>,
    val status: String,
    val updatedAt: String,
    val user: com.v2ademo.models.model.LoginUsers,
    val validator: com.v2ademo.models.model.LoginValidator
)
data class LoginLocation(
    val coordinates: List<Double>,
    val type: String
)
data class LoginValidator(
    val deviceType: String,
    val earning: Int,
    val fcmToken: String,
    val notificationCount: Int,
    val rating: Int
)
data class LoginUsers(
    val deviceType: String,
    val earning: Int,
    val fcmToken: String,
    val notificationCount: Int,
    val rating: Int
)
