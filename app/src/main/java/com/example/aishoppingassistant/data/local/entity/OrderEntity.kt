package com.example.aishoppingassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val userId: String,
    val totalAmount: Double,
    val status: String, // PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED
    val shippingAddress: String,
    val paymentMethod: String,
    val paymentStatus: String = "", // pending / paid / failed
    val createdAt: Long,
    val updatedAt: Long,
    val itemsJson: String // JSON string of order items
)
