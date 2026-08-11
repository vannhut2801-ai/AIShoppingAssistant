package com.example.aishoppingassistant.domain.model

enum class DiscountType {
    PERCENTAGE,
    FIXED
}

data class Coupon(
    val id: String = "",
    val code: String = "",
    val description: String = "",
    val discountType: DiscountType = DiscountType.PERCENTAGE,
    val discountValue: Double = 0.0,
    val minOrderValue: Double = 0.0,
    val maxDiscount: Double? = null,
    val expiryDate: Long = 0L,
    val usageLimit: Int = 0,
    val usedCount: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = 0L
)

data class UserCoupon(
    val userId: String = "",
    val couponId: String = "",
    val couponCode: String = "",
    val isUsed: Boolean = false,
    val claimedAt: Long = 0L
)

data class DiscountResult(
    val isValid: Boolean = false,
    val discountAmount: Double = 0.0,
    val couponCode: String = "",
    val message: String = ""
)
