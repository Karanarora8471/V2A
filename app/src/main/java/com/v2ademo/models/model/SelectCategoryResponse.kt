package com.v2ademo.models.model

data class SelectCategoryResponse(
    val `data`: List<SelectCategoryData>,
    val message: String,
    val time: String
)
data class SelectCategoryData(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val name: String,
    val updatedAt: String
)