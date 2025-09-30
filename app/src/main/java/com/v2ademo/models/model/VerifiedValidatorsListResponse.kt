package com.v2ademo.models.model

data class VerifiedValidatorsListResponse(
    val `data`: VerifiedValidatorData,
    val message: String,
    val time: String
)
data class VerifiedValidatorData(
    val validators: List<ValidatorData>
)
data class ValidatorData(
    val id: String,
    val name: String,
    val phone: String,
    val profileImage: Any
)