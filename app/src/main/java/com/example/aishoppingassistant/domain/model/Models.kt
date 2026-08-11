package com.example.aishoppingassistant.domain.model

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val brand: String,
    val rating: Float,
    val stockCount: Int,
    val barcode: String?,
    val originalPrice: Double = 0.0,
    val discountPrice: Double? = null,
    val imageUrls: List<String> = emptyList(),
    val reviewCount: Int = 0,
    val highlights: List<String> = emptyList(),
    val features: List<String> = emptyList(),
    val colors: List<String> = emptyList()
)

data class CartItem(
    val productId: String,
    val name: String,
    val price: Double,
    val imageUrl: String,
    val quantity: Int,
    val variant: String = "",
    val selectedSize: String = "",
    val selectedColor: String = ""
)

data class Order(
    val orderId: String,
    val userId: String,
    val totalAmount: Double,
    val status: OrderStatus,
    val shippingAddress: String,
    val paymentMethod: String,
    val paymentStatus: String = "", // "pending" / "paid" / "failed"
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<OrderItem>
)

data class OrderItem(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val price: Double
)

enum class OrderStatus(val label: String) {
    PENDING("Chờ xác nhận"),
    CONFIRMED("Đã xác nhận"),
    SHIPPING("Đang giao"),
    DELIVERED("Đã giao"),
    CANCELLED("Đã hủy")
}

data class ChatMessage(
    val id: String = "",
    val userId: String = "",
    val message: String = "",
    val timestamp: Long = 0L,
    val isAdmin: Boolean = false,
    // backward compatibility for ChatBot
    val role: String = "",
    val content: String = ""
)

data class Review(
    val reviewId: String = "",
    val orderId: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val createdAt: Long = 0L,
    val reply: String = "",
    val replyAt: Long = 0L,
    val imageUrls: List<String> = emptyList(),
    val isHidden: Boolean = false
)

data class Category(
    val id: String = "",
    val name: String = "",
    val icon: String = ""
)

data class AdminSettings(
    val lowStockAlert: Boolean = true,
    val emailNotifications: Boolean = false,
    val autoConfirmOrders: Boolean = false,
    val currency: String = "VND"
)

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val phone: String = "",
    val wishlistIds: List<String> = emptyList(),
    val role: String = "customer",
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = 0L,
    val isActive: Boolean = true
)

data class Promo(
    val id: String = "",
    val code: String = "",
    val discountType: String = "percentage",
    val discountValue: Double = 0.0,
    val minOrder: Double = 0.0,
    val maxDiscount: Double = 0.0,
    val active: Boolean = true,
    val expiryDate: Long = 0L
)

data class Voucher(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val discountType: String = "fixed",
    val discountValue: Double = 0.0,
    val minOrder: Double = 0.0,
    val maxDiscount: Double = 0.0,
    val active: Boolean = true,
    val expiryDate: Long = 0L
)

// ── Checkout ──────────────────────────────────────────────────
data class Address(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val street: String = "",
    val city: String = "",
    val district: String = "",
    val isDefault: Boolean = false
)

enum class ShippingMethod(val label: String, val duration: String, val fee: Double) {
    STANDARD("Giao hàng tiêu chuẩn", "3-5 ngày", 0.0),
    EXPRESS("Giao hàng nhanh", "1-2 ngày", 15000.0),
    SAME_DAY("Giao hàng hỏa tốc", "Trong ngày", 30000.0)
}

enum class PaymentMethod { COD, MOMO, ZALOPAY, CARD }

data class AppliedCoupon(
    val code: String,
    val discountAmount: Double,
    val description: String
)

// ── Admin ────────────────────────────────────────────────────
data class ShopInfo(
    val shopName: String = "",
    val shopSlogan: String = "",
    val shopAddress: String = "",
    val shopPhone: String = "",
    val shopEmail: String = "",
    val shopDescription: String = "",
    val logoUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "general",
    val orderId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ── Promo Banner ──────────────────────────────────────────────────
data class PromoBanner(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val backgroundColor: String = "",
    val linkType: String = "",
    val linkValue: String = "",
    val order: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// ── Flash Sale ──────────────────────────────────────────────────
data class FlashSale(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val originalPrice: Double = 0.0,
    val salePrice: Double = 0.0,
    val discountPercent: Int = 0,
    val stockCount: Int = 0,
    val soldCount: Int = 0,
    val startTime: Long = 0,
    val endTime: Long = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
