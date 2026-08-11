package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.PromoBanner
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromoBannerRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("promo_banners")

    suspend fun getActiveBanners(): List<PromoBanner> {
        return try {
            collection
                .whereEqualTo("isActive", true)
                .get()
                .await()
                .documents
                .mapNotNull { doc -> doc.toPromoBanner() }
                .sortedBy { it.order }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllBanners(): List<PromoBanner> {
        return try {
            collection
                .get()
                .await()
                .documents
                .mapNotNull { doc -> doc.toPromoBanner() }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addBanner(banner: PromoBanner): Result<String> {
        return try {
            val data = banner.toMap()
            val docRef = collection.add(data).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBanner(banner: PromoBanner): Result<Unit> {
        return try {
            collection.document(banner.id).set(banner.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(id: String): Result<Unit> {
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

    private fun com.google.firebase.firestore.DocumentSnapshot.toPromoBanner(): PromoBanner? {
        val data = this.data ?: return null
        return PromoBanner(
            id = this.id,
            title = data["title"] as? String ?: "",
            subtitle = data["subtitle"] as? String ?: "",
            imageUrl = data["imageUrl"] as? String ?: "",
            backgroundColor = data["backgroundColor"] as? String ?: "",
            linkType = data["linkType"] as? String ?: "",
            linkValue = data["linkValue"] as? String ?: "",
            order = (data["order"] as? Number)?.toInt() ?: 0,
            isActive = data["isActive"] as? Boolean ?: true,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun PromoBanner.toMap(): Map<String, Any?> {
        return mapOf(
            "title" to title,
            "subtitle" to subtitle,
            "imageUrl" to imageUrl,
            "backgroundColor" to backgroundColor,
            "linkType" to linkType,
            "linkValue" to linkValue,
            "order" to order,
            "isActive" to isActive,
            "createdAt" to createdAt
        )
    }
}
