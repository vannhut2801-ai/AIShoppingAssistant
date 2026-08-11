package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.Promo
import com.example.aishoppingassistant.domain.model.Voucher
import com.example.aishoppingassistant.domain.repository.PromoRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromoRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : PromoRepository {

    override suspend fun validatePromoCode(code: String): Result<Promo> {
        return try {
            val snapshot = firestore.collection("promos")
                .whereEqualTo("code", code)
                .whereEqualTo("active", true)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return Result.failure(Exception("Mã giảm giá không hợp lệ"))
            }

            val promo = snapshot.documents[0].toObject(Promo::class.java)
                ?: return Result.failure(Exception("Lỗi đọc dữ liệu"))

            if (promo.expiryDate > 0 && promo.expiryDate < System.currentTimeMillis()) {
                return Result.failure(Exception("Mã giảm giá đã hết hạn"))
            }

            Result.success(promo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAvailableVouchers(userId: String): List<Voucher> {
        return try {
            val userVouchers = firestore.collection("vouchers")
                .whereEqualTo("userId", userId)
                .whereEqualTo("active", true)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Voucher::class.java) }

            val globalVouchers = firestore.collection("vouchers")
                .whereEqualTo("userId", "")
                .whereEqualTo("active", true)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Voucher::class.java) }

            userVouchers + globalVouchers
        } catch (e: Exception) {
            emptyList()
        }
    }
}
