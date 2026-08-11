package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.data.local.dao.CartDao
import com.example.aishoppingassistant.data.local.entity.CartItemEntity
import com.example.aishoppingassistant.domain.model.CartItem
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.AuthRepository
import com.example.aishoppingassistant.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val dao: CartDao,
    private val authRepository: AuthRepository
) : CartRepository {

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    override fun getCartItems(): Flow<List<CartItem>> {
        val userId = currentUserId ?: return emptyFlow()
        return dao.getAllCartItems(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCartTotal(): Flow<Double> {
        val userId = currentUserId ?: return emptyFlow()
        return dao.getCartTotal(userId).map { it ?: 0.0 }
    }

    override fun getCartCount(): Flow<Int> {
        val userId = currentUserId ?: return emptyFlow()
        return dao.getCartCount(userId)
    }

    override suspend fun addToCart(product: Product, quantity: Int, size: String?, color: String?) {
        val userId = currentUserId ?: return
        val variant = buildVariant(size, color)
        val existing = dao.getCartItem(product.id, userId, variant)
        if (existing != null) {
            dao.updateQuantity(product.id, userId, existing.quantity + quantity, variant)
        } else {
            dao.insert(
                CartItemEntity(
                    productId = product.id,
                    userId = userId,
                    name = product.name,
                    price = product.price,
                    imageUrl = product.imageUrl,
                    quantity = quantity,
                    variant = variant,
                    selectedSize = size ?: "",
                    selectedColor = color ?: ""
                )
            )
        }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int, variant: String) {
        val userId = currentUserId ?: return
        if (quantity <= 0) {
            dao.getCartItem(productId, userId, variant)?.let { dao.delete(it) }
        } else {
            dao.updateQuantity(productId, userId, quantity, variant)
        }
    }

    override suspend fun removeFromCart(productId: String, variant: String) {
        val userId = currentUserId ?: return
        dao.getCartItem(productId, userId, variant)?.let { dao.delete(it) }
    }

    override suspend fun clearCart() {
        val userId = currentUserId ?: return
        dao.clearCart(userId)
    }

    private fun buildVariant(size: String?, color: String?): String {
        val parts = listOfNotNull(
            color?.takeIf { it.isNotBlank() },
            size?.takeIf { it.isNotBlank() }
        )
        return parts.joinToString(" / ")
    }

    private fun CartItemEntity.toDomain() = CartItem(
        productId = productId,
        name = name,
        price = price,
        imageUrl = imageUrl,
        quantity = quantity,
        variant = variant,
        selectedSize = selectedSize,
        selectedColor = selectedColor
    )
}
