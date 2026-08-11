package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.FlashSale
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashSaleRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("flash_sales")

    suspend fun getActiveFlashSales(): List<FlashSale> {
        return try {
            val now = System.currentTimeMillis()
            collection
                .whereEqualTo("isActive", true)
                .whereGreaterThan("endTime", now)
                .orderBy("endTime", Query.Direction.ASCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { doc -> doc.toFlashSale() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllFlashSales(): List<FlashSale> {
        return try {
            collection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { doc -> doc.toFlashSale() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addFlashSale(sale: FlashSale): Result<String> {
        return try {
            val data = sale.toMap()
            val docRef = collection.add(data).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateFlashSale(sale: FlashSale): Result<Unit> {
        return try {
            collection.document(sale.id).set(sale.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFlashSale(id: String): Result<Unit> {
        return try {
            collection.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleActive(id: String, active: Boolean): Result<Unit> {
        return try {
            collection.document(id).update("isActive", active).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toFlashSale(): FlashSale? {
        val data = this.data ?: return null
        return FlashSale(
            id = this.id,
            productId = data["productId"] as? String ?: "",
            productName = data["productName"] as? String ?: "",
            productImage = data["productImage"] as? String ?: "",
            originalPrice = (data["originalPrice"] as? Number)?.toDouble() ?: 0.0,
            salePrice = (data["salePrice"] as? Number)?.toDouble() ?: 0.0,
            discountPercent = (data["discountPercent"] as? Number)?.toInt() ?: 0,
            stockCount = (data["stockCount"] as? Number)?.toInt() ?: 0,
            soldCount = (data["soldCount"] as? Number)?.toInt() ?: 0,
            startTime = (data["startTime"] as? Number)?.toLong() ?: 0,
            endTime = (data["endTime"] as? Number)?.toLong() ?: 0,
            isActive = data["isActive"] as? Boolean ?: true,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun FlashSale.toMap(): Map<String, Any?> {
        return mapOf(
            "productId" to productId,
            "productName" to productName,
            "productImage" to productImage,
            "originalPrice" to originalPrice,
            "salePrice" to salePrice,
            "discountPercent" to discountPercent,
            "stockCount" to stockCount,
            "soldCount" to soldCount,
            "startTime" to startTime,
            "endTime" to endTime,
            "isActive" to isActive,
            "createdAt" to createdAt
        )
    }
}
