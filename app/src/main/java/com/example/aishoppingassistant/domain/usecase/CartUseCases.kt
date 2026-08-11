package com.example.aishoppingassistant.domain.usecase

import com.example.aishoppingassistant.domain.model.CartItem
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCartItemsUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke(): Flow<List<CartItem>> = repository.getCartItems()
}

class GetCartTotalUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke(): Flow<Double> = repository.getCartTotal()
}

class GetCartCountUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke(): Flow<Int> = repository.getCartCount()
}

class AddToCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(product: Product, quantity: Int = 1, size: String? = null, color: String? = null) {
        repository.addToCart(product, quantity, size, color)
    }
}

class UpdateCartQuantityUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(productId: String, quantity: Int, variant: String = "") {
        repository.updateQuantity(productId, quantity, variant)
    }
}

class RemoveFromCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(productId: String, variant: String = "") {
        repository.removeFromCart(productId, variant)
    }
}

class ClearCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke() {
        repository.clearCart()
    }
}
