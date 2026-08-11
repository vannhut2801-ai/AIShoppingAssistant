package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.Coupon
import com.example.aishoppingassistant.domain.model.DiscountResult
import com.example.aishoppingassistant.domain.model.DiscountType
import com.example.aishoppingassistant.domain.model.UserCoupon
import com.example.aishoppingassistant.domain.repository.CouponRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class CouponRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CouponRepository {

    private val couponsCollection = firestore.collection("coupons")
    private val userCouponsCollection = firestore.collection("user_coupons")

    override suspend fun getAvailableCoupons(): List<Coupon> {
        val now = System.currentTimeMillis()
        val snapshot = couponsCollection
            .whereEqualTo("isActive", true)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toCoupon() }
            .filter { it.expiryDate > now && it.usedCount < it.usageLimit }
            .sortedBy { it.expiryDate }
    }

    override suspend fun claimCoupon(userId: String, couponId: String): Result<Unit> {
        return try {
            // Pre-check: user already claimed?
            val existingQuery = userCouponsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("couponId", couponId)
                .get()
                .await()
            if (!existingQuery.isEmpty) throw Exception("You already claimed this coupon")

            firestore.runTransaction { transaction ->
                val couponRef = couponsCollection.document(couponId)
                val couponSnap = transaction.get(couponRef)
                val coupon = couponSnap.toCoupon() ?: throw Exception("Coupon not found")

                val now = System.currentTimeMillis()
                if (!coupon.isActive) throw Exception("Coupon is inactive")
                if (coupon.expiryDate < now) throw Exception("Coupon has expired")
                if (coupon.usedCount >= coupon.usageLimit) throw Exception("Coupon usage limit reached")

                // Update usedCount
                transaction.update(couponRef, "usedCount", coupon.usedCount + 1)

                // Write UserCoupon
                val userCouponRef = userCouponsCollection.document(UUID.randomUUID().toString())
                val data = mapOf(
                    "userId" to userId,
                    "couponId" to couponId,
                    "couponCode" to coupon.code,
                    "isUsed" to false,
                    "claimedAt" to now
                )
                transaction.set(userCouponRef, data)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserCoupons(userId: String): List<UserCoupon> {
        val snapshot = userCouponsCollection
            .whereEqualTo("userId", userId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toUserCoupon() }
    }

    override suspend fun getCouponsByIds(couponIds: List<String>): List<Coupon> {
        if (couponIds.isEmpty()) return emptyList()
        val result = mutableListOf<Coupon>()
        // Firestore 'whereIn' supports max 10 values per batch
        couponIds.chunked(10).forEach { chunk ->
            val snapshot = couponsCollection
                .whereIn("id", chunk)
                .get()
                .await()
            result.addAll(snapshot.documents.mapNotNull { it.toCoupon() })
        }
        return result
    }

    override suspend fun applyCoupon(code: String, orderValue: Double): Result<DiscountResult> {
        return try {
            val snapshot = couponsCollection
                .whereEqualTo("code", code)
                .limit(1)
                .get()
                .await()

            val coupon = snapshot.documents.firstOrNull()?.toCoupon()
                ?: return Result.success(DiscountResult(
                    isValid = false, couponCode = code,
                    message = "Invalid coupon code"
                ))

            val now = System.currentTimeMillis()
            if (!coupon.isActive) {
                return Result.success(DiscountResult(
                    isValid = false, couponCode = code,
                    message = "This coupon is no longer active"
                ))
            }
            if (coupon.expiryDate < now) {
                return Result.success(DiscountResult(
                    isValid = false, couponCode = code,
                    message = "This coupon has expired"
                ))
            }
            if (coupon.usedCount >= coupon.usageLimit) {
                return Result.success(DiscountResult(
                    isValid = false, couponCode = code,
                    message = "This coupon has reached its usage limit"
                ))
            }
            if (orderValue < coupon.minOrderValue) {
                return Result.success(DiscountResult(
                    isValid = false, couponCode = code,
                    message = "Minimum order value not met"
                ))
            }

            val discountAmount = when (coupon.discountType) {
                DiscountType.PERCENTAGE -> {
                    val raw = orderValue * coupon.discountValue / 100.0
                    if (coupon.maxDiscount != null) minOf(raw, coupon.maxDiscount) else raw
                }
                DiscountType.FIXED -> coupon.discountValue
            }

            Result.success(DiscountResult(
                isValid = true,
                discountAmount = discountAmount,
                couponCode = code,
                message = "Coupon applied: -${"%.2f".format(discountAmount)}"
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Admin CRUD ──────────────────────────────────────────────

    override suspend fun getAllCoupons(): List<Coupon> {
        val snapshot = couponsCollection.get().await()
        return snapshot.documents.mapNotNull { it.toCoupon() }
    }

    override suspend fun addCoupon(coupon: Coupon): Result<Coupon> {
        return try {
            val id = coupon.id.ifBlank { UUID.randomUUID().toString() }
            val now = System.currentTimeMillis()
            val data = couponToMap(coupon.copy(id = id, createdAt = if (coupon.createdAt == 0L) now else coupon.createdAt))
            couponsCollection.document(id).set(data).await()
            Result.success(coupon.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateCoupon(coupon: Coupon): Result<Coupon> {
        return try {
            val data = couponToMap(coupon)
            couponsCollection.document(coupon.id).set(data).await()
            Result.success(coupon)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCoupon(couponId: String): Result<Unit> {
        return try {
            couponsCollection.document(couponId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Convert helpers ─────────────────────────────────────────

    private fun couponToMap(coupon: Coupon): Map<String, Any?> {
        return mapOf(
            "id" to coupon.id,
            "code" to coupon.code,
            "description" to coupon.description,
            "discountType" to coupon.discountType.name,
            "discountValue" to coupon.discountValue,
            "minOrderValue" to coupon.minOrderValue,
            "maxDiscount" to coupon.maxDiscount,
            "expiryDate" to coupon.expiryDate,
            "usageLimit" to coupon.usageLimit,
            "usedCount" to coupon.usedCount,
            "isActive" to coupon.isActive,
            "createdAt" to coupon.createdAt
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toCoupon(): Coupon? {
        val data = data ?: return null
        return Coupon(
            id = data["id"] as? String ?: id,
            code = data["code"] as? String ?: "",
            description = data["description"] as? String ?: "",
            discountType = try {
                DiscountType.valueOf(data["discountType"] as? String ?: "PERCENTAGE")
            } catch (_: Exception) { DiscountType.PERCENTAGE },
            discountValue = (data["discountValue"] as? Number)?.toDouble() ?: 0.0,
            minOrderValue = (data["minOrderValue"] as? Number)?.toDouble() ?: 0.0,
            maxDiscount = (data["maxDiscount"] as? Number)?.toDouble(),
            expiryDate = (data["expiryDate"] as? Number)?.toLong() ?: 0L,
            usageLimit = (data["usageLimit"] as? Number)?.toInt() ?: 0,
            usedCount = (data["usedCount"] as? Number)?.toInt() ?: 0,
            isActive = data["isActive"] as? Boolean ?: true,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUserCoupon(): UserCoupon? {
        val data = data ?: return null
        return UserCoupon(
            userId = data["userId"] as? String ?: "",
            couponId = data["couponId"] as? String ?: "",
            couponCode = data["couponCode"] as? String ?: "",
            isUsed = data["isUsed"] as? Boolean ?: false,
            claimedAt = (data["claimedAt"] as? Number)?.toLong() ?: 0L
        )
    }
}
