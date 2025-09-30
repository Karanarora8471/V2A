package com.v2ademo.models.model

data class TransactionResponse(
    val `data`: TransactionData,
    val message: String,
    val time: String
)
data class TransactionData(
    val transaction: TransactionResponseData
)
data class TransactionResponseData(
    val count: Int,
    val currentPage: Int,
    val totalPages: Int,
    val transactions: List<TransactionXX>
)
data class TransactionXX(
    val __v: Int,
    val _id: String,
    val amount: Int,
    val createdAt: String,
    val name: String,
    val order: String,
    val status: String,
    val transactionDate: String,
    val transactionId: String,
    val transactionOwner: String,
    val type: String,
    val updatedAt: String,
    val user: String
)