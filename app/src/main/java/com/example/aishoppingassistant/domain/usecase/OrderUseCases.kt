package com.example.aishoppingassistant.domain.usecase

import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderItem
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserOrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    operator fun invoke(userId: String): Flow<List<Order>> = repository.getUserOrders(userId)
}

class GetOrdersByStatusUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    operator fun invoke(userId: String, status: OrderStatus): Flow<List<Order>> =
        repository.getOrdersByStatus(userId, status)
}

class CreateOrderUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(
        userId: String,
        items: List<OrderItem>,
        shippingAddress: String,
        paymentMethod: String
    ): Result<Order> = repository.createOrder(userId, items, shippingAddress, paymentMethod)
}

class UpdateOrderStatusUseCase @Inject constructor(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(orderId: String, status: OrderStatus): Result<Unit> {
        return try {
            orderRepository.updateOrderStatus(orderId, status)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class CancelOrderUseCase @Inject constructor(
    private val orderRepository: OrderRepository,
    private val productRepository: com.example.aishoppingassistant.domain.repository.ProductRepository
) {
    suspend operator fun invoke(order: Order): Result<Unit> {
        return try {
            order.items.forEach { item ->
                val product = productRepository.getProductById(item.productId)
                if (product != null) {
                    productRepository.updateStock(item.productId, product.stockCount + item.quantity)
                }
            }
            orderRepository.updateOrderStatus(order.orderId, OrderStatus.CANCELLED)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetOrderByIdUseCase @Inject constructor(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(orderId: String): Order? {
        return orderRepository.getOrderById(orderId)
    }
}
