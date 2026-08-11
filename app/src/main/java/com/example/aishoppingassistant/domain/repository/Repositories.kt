package com.example.aishoppingassistant.domain.repository

import com.example.aishoppingassistant.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(category: String? = null): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    suspend fun getProductById(id: String): Product?
    suspend fun getProductByBarcode(barcode: String): Product?
    suspend fun addProduct(product: Product, imageBytes: List<ByteArray>?): Result<Product>
    suspend fun updateProduct(product: Product, imageBytes: List<ByteArray>?): Result<Product>
    suspend fun deleteProduct(productId: String): Result<Unit>
    suspend fun updateStock(productId: String, newStock: Int): Result<Unit>
}

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    fun getCartTotal(): Flow<Double>
    fun getCartCount(): Flow<Int>
    suspend fun addToCart(product: Product, quantity: Int = 1, size: String? = null, color: String? = null)
    suspend fun updateQuantity(productId: String, quantity: Int, variant: String = "")
    suspend fun removeFromCart(productId: String, variant: String = "")
    suspend fun clearCart()
}

interface OrderRepository {
    fun getAllOrders(): Flow<List<Order>>
    fun getUserOrders(userId: String): Flow<List<Order>>
    fun getOrdersByStatus(userId: String, status: OrderStatus): Flow<List<Order>>
    suspend fun getOrderById(orderId: String): Order?
    suspend fun createOrder(
        userId: String,
        items: List<OrderItem>,
        shippingAddress: String,
        paymentMethod: String,
        paymentStatus: String = "pending", // pending / paid / failed
        orderId: String? = null // dùng cho thanh toán online để khớp mã đơn với gateway
    ): Result<Order>
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus)
}

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<String>
    suspend fun signUp(email: String, password: String): Result<String>
    suspend fun signOut()
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun updateDisplayName(name: String): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getCurrentUserId(): String?
}

interface ReviewRepository {
    suspend fun submitReview(review: Review, imageUris: List<String> = emptyList()): Result<Unit>
    suspend fun getUserReviews(userId: String): List<Review>
    suspend fun getOrderReviews(orderId: String): List<Review>
    suspend fun getProductReviews(productId: String): List<Review>
    suspend fun getAllReviews(): List<Review>
    suspend fun submitReply(reviewId: String, reply: String): Result<Unit>
    suspend fun toggleReviewHidden(reviewId: String, isHidden: Boolean): Result<Unit>
}

interface ChatBotRepository {
    suspend fun sendMessage(message: String, context: List<ChatMessage>): Result<ChatResponse>
    suspend fun getRecommendations(userPreferences: String): Result<ChatResponse>
}

interface ChatRepository {
    suspend fun sendMessage(chatMessage: ChatMessage): Result<Unit>
    fun getMessages(userId: String): Flow<List<ChatMessage>>
    fun getAllChats(): Flow<List<ChatMessage>>
}

interface CouponRepository {
    suspend fun getAvailableCoupons(): List<Coupon>
    suspend fun claimCoupon(userId: String, couponId: String): Result<Unit>
    suspend fun getUserCoupons(userId: String): List<UserCoupon>
    suspend fun getCouponsByIds(couponIds: List<String>): List<Coupon>
    suspend fun applyCoupon(code: String, orderValue: Double): Result<DiscountResult>

    // Admin
    suspend fun getAllCoupons(): List<Coupon>
    suspend fun addCoupon(coupon: Coupon): Result<Coupon>
    suspend fun updateCoupon(coupon: Coupon): Result<Coupon>
    suspend fun deleteCoupon(couponId: String): Result<Unit>
}

interface NotificationRepository {
    suspend fun getNotifications(userId: String): List<AppNotification>
    suspend fun markAsRead(notificationId: String)
    suspend fun markAllAsRead(userId: String)
    suspend fun getUnreadCount(userId: String): Int
}
