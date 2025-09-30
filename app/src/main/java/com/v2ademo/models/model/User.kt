package com.v2ademo.models.model

data class User(
    val __v: Int,
    val _id: String,
    val address: String,
    val bankAccountId: String,
    val contactId: String,
    val countryCode: String,
    val createdAt: String,
    val currentRole: String,
    val email: String,
    val enabled: Boolean,
    val fullName: String,
    val isoCode: String,
    val kycStatus: String,
    val location: LocationX,
    val phone: String,
    val profileImage: Any,
    val role: List<String>,
    val status: String,
    val updatedAt: String,
    val user: UserX,
    val validator: ValidatorX
)