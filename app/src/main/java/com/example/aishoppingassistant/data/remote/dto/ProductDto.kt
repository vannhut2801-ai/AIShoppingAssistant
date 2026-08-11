package com.example.aishoppingassistant.data.remote.dto

import com.google.gson.annotations.SerializedName

data class OrderRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("items") val items: List<OrderItemDto>,
    @SerializedName("shipping_address") val shippingAddress: String,
    @SerializedName("payment_method") val paymentMethod: String
)

data class OrderItemDto(
    @SerializedName("product_id") val productId: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("price") val price: Double
)

data class OrderResponse(
    @SerializedName("order_id") val orderId: String,
    @SerializedName("status") val status: String,
    @SerializedName("total_amount") val totalAmount: Double,
    @SerializedName("created_at") val createdAt: Long
)

data class ChatRequest(
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("context") val context: List<ChatMessageDto>? = null
)

data class ChatMessageDto(
    @SerializedName("role") val role: String, // "user" or "assistant"
    @SerializedName("content") val content: String
)

data class ChatResponse(
    @SerializedName("reply") val reply: String,
    @SerializedName("suggestions") val suggestions: List<String>?
)
