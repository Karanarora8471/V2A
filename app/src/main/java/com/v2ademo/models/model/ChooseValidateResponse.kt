package com.v2ademo.models.model

data class ChooseValidateResponse(
    val `data`: ChooseValidateData,
    val message: String,
    val time: String
)
data class ChooseValidateData(
    val IsBankAdded: Boolean
)