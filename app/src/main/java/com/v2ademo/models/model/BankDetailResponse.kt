package com.v2ademo.models.model

data class BankDetailResponse(
    val `data`: BankData,
    val message: String,
    val time: String
)
data class BankData(
    val account_type: String,
    val active: Boolean,
    val bank_account: BankAccount,
    val batch_id: Any,
    val contact_id: String,
    val created_at: Int,
    val entity: String,
    val id: String
)
data class BankAccount(
    val account_number: String,
    val bank_name: String,
    val ifsc: String,
    val name: String,
    val notes: List<Any>
)