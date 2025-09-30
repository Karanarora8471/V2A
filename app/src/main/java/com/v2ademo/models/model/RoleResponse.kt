package com.v2ademo.models.model

data class RoleResponse(
    val `data`: com.v2ademo.models.model.DataXXX,
    val message: String,
    val time: String
)
data class DataXXX(
    val token: String,
    val user: com.v2ademo.models.model.UserXXXXXX
)
data class UserXXXXXX(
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
    val location: com.v2ademo.models.model.LocationXXXX,
    val phone: String,
    val profileImage: Any,
    val role: List<String>,
    val status: String,
    val updatedAt: String,
    val user: com.v2ademo.models.model.UserXXXXXXX,
    val validator: com.v2ademo.models.model.ValidatorXXXX
)
data class LocationXXXX(
    val coordinates: List<Double>,
    val type: String
)

data class UserXXXXXXX(
    val deviceType: Any,
    val earning: Int,
    val fcmToken: Any,
    val notificationCount: Int,
    val rating: Int
)
data class ValidatorXXXX(
    val deviceType: Any,
    val earning: Int,
    val fcmToken: Any,
    val notificationCount: Int,
    val rating: Int
)