package com.example.aishoppingassistant.data.local.entity

import androidx.room.Entity

@Entity(tableName = "cart_items", primaryKeys = ["productId", "userId", "variant"])
data class CartItemEntity(
    val productId: String,
    val userId: String,
    val name: String,
    val price: Double,
    val imageUrl: String,
    val quantity: Int,
    val variant: String = "",
    val selectedSize: String = "",
    val selectedColor: String = ""
)
