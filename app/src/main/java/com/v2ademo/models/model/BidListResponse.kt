package com.v2ademo.models.model

data class BidListResponse(
    val `data`: BidListData,
    val message: String,
    val time: String
)
data class BidListData(
    val orderBids: OrderBids
)
data class OrderBids(
    val bids: List<Bid>,
    val count: Int,
    val currentPage: Int,
    val totalPages: Int
)
data class Bid(
    val __v: Int,
    val _id: String,
    val amount: Int,
    val bidder: Bidder,
    val createdAt: String,
    val order: BidOrder,
    val status: String,
    val updatedAt: String
)
data class Bidder(
    val _id: String,
    val fullName: String,
    val phone: String,
    val profileImage: String
)

data class BidOrder(
    val _id: String,
    val product: BidListProduct,
    val status: String
)
data class BidListProduct(
    val __v: Int,
    val _id: String,
    val address: String,
    val category: String,
    val createdAt: String,
    val description: String,
    val enabled: Boolean,
    val history: Any,
    val images: List<String>,
    val location: BidListLocation,
    val name: String,
    val price: Int,
    val status: String,
    val updatedAt: String
)
data class BidListLocation(
    val coordinates: List<Double>,
    val type: String
)