package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.data.local.dao.OrderDao
import com.example.aishoppingassistant.data.local.entity.OrderEntity
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderItem
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.domain.repository.OrderRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val dao: OrderDao
) : OrderRepository {

    private val gson = Gson()

    override fun getAllOrders(): Flow<List<Order>> {
        return dao.getAllOrders().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getUserOrders(userId: String): Flow<List<Order>> {
        return dao.getOrdersByUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getOrdersByStatus(userId: String, status: OrderStatus): Flow<List<Order>> {
        return dao.getOrdersByStatus(userId, status.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getOrderById(orderId: String): Order? {
        return dao.getOrderById(orderId)?.toDomain()
    }

    override suspend fun createOrder(
        userId: String,
        items: List<OrderItem>,
        shippingAddress: String,
        paymentMethod: String,
        paymentStatus: String,
        orderId: String?
    ): Result<Order> {
        return try {
            val now = System.currentTimeMillis()
            val totalAmount = items.sumOf { it.price * it.quantity }
            val entity = OrderEntity(
                orderId = orderId ?: "ORD-${UUID.randomUUID().toString().take(8).uppercase()}",
                userId = userId,
                totalAmount = totalAmount,
                status = OrderStatus.PENDING.name,
                shippingAddress = shippingAddress,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                createdAt = now,
                updatedAt = now,
                itemsJson = gson.toJson(items)
            )
            dao.insert(entity)
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        dao.updateStatus(orderId, status.name, System.currentTimeMillis())
    }

    private fun OrderEntity.toDomain(): Order {
        val itemType = object : TypeToken<List<OrderItem>>() {}.type
        val items: List<OrderItem> = try {
            gson.fromJson(itemsJson, itemType)
        } catch (e: Exception) {
            emptyList()
        }
        return Order(
            orderId = orderId,
            userId = userId,
            totalAmount = totalAmount,
            status = try { OrderStatus.valueOf(status) } catch (e: Exception) { OrderStatus.PENDING },
            shippingAddress = shippingAddress,
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus,
            createdAt = createdAt,
            updatedAt = updatedAt,
            items = items
        )
    }
}
