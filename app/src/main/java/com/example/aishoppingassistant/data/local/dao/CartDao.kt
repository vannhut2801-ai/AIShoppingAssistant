package com.example.aishoppingassistant.data.local.dao

import androidx.room.*
import com.example.aishoppingassistant.data.local.entity.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun getAllCartItems(userId: String): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND userId = :userId AND variant = :variant")
    suspend fun getCartItem(productId: String, userId: String, variant: String = ""): CartItemEntity?

    @Query("SELECT SUM(price * quantity) FROM cart_items WHERE userId = :userId")
    fun getCartTotal(userId: String): Flow<Double?>

    @Query("SELECT COUNT(*) FROM cart_items WHERE userId = :userId")
    fun getCartCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE productId = :productId AND userId = :userId AND variant = :variant")
    suspend fun updateQuantity(productId: String, userId: String, quantity: Int, variant: String = "")

    @Delete
    suspend fun delete(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCart(userId: String)
}
