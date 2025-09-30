package com.v2ademo.models.model

data class UploadFileResponse(
    val `data`: UploadData,
    val message: String,
    val time: String
)
data class UploadData(
    val `data`: UploadFileData
)
data class UploadFileData(
    val __v: Int,
    val _id: String,
    val address: String,
    val category: String,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: List<String>,
    val location: UploadLocation,
    val name: String,
    val price: Int,
    val status: Any,
    val updatedAt: String
)
data class UploadLocation(
    val coordinates: List<Double>,
    val type: String
)