package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.domain.repository.ReviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : ReviewRepository {

    companion object {
        private const val COLLECTION = "reviews"
        private const val STORAGE_PATH = "review_images"
    }

    override suspend fun submitReview(review: Review, imageUris: List<String>): Result<Unit> {
        return try {
            val docRef = firestore.collection(COLLECTION).document()
            val reviewId = docRef.id
            val now = System.currentTimeMillis()

            // Upload images to Firebase Storage
            val imageUrls = mutableListOf<String>()
            imageUris.take(3).forEachIndexed { index, uri ->
                try {
                    val url = uploadReviewImage(review.productId, review.userId, now, index, uri)
                    imageUrls.add(url)
                } catch (e: Exception) {
                    // Skip failed uploads, continue saving review
                    e.printStackTrace()
                }
            }

            val data = mapOf(
                "reviewId" to reviewId,
                "orderId" to review.orderId,
                "productId" to review.productId,
                "userId" to review.userId,
                "userName" to review.userName.ifBlank { review.userId },
                "rating" to review.rating,
                "comment" to review.comment,
                "createdAt" to now,
                "reply" to "",
                "replyAt" to 0L,
                "imageUrls" to imageUrls
            )
            docRef.set(data).await()

            // Atomically update Product document: reviewCount + rating
            updateProductReviewStats(review.productId, review.rating)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun uploadReviewImage(
        productId: String,
        userId: String,
        timestamp: Long,
        index: Int,
        localUri: String
    ): String {
        val fileName = "${productId}_${userId}_${timestamp}_${index}.jpg"
        val ref = storage.reference.child("$STORAGE_PATH/$fileName")
        val uploadTask = ref.putFile(android.net.Uri.parse(localUri))
        uploadTask.await()
        return ref.downloadUrl.await().toString()
    }

    private suspend fun updateProductReviewStats(productId: String, newRating: Float) {
        try {
            val productRef = firestore.collection("products").document(productId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(productRef)
                val currentCount = snapshot.getLong("reviewCount")?.toInt() ?: 0
                val currentRating = snapshot.getDouble("rating")?.toFloat() ?: 0f

                val newCount = currentCount + 1
                val newAverageRating =
                    ((currentRating * currentCount) + newRating) / newCount

                transaction.update(
                    productRef,
                    mapOf(
                        "reviewCount" to newCount,
                        "rating" to newAverageRating
                    )
                )
            }.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun getUserReviews(userId: String): List<Review> {
        return try {
            firestore.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .map { it.toReview() }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getOrderReviews(orderId: String): List<Review> {
        return try {
            firestore.collection(COLLECTION)
                .whereEqualTo("orderId", orderId)
                .get()
                .await()
                .map { it.toReview() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getProductReviews(productId: String): List<Review> {
        return try {
            firestore.collection(COLLECTION)
                .whereEqualTo("productId", productId)
                .get()
                .await()
                .map { it.toReview() }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getAllReviews(): List<Review> {
        return try {
            firestore.collection(COLLECTION)
                .get()
                .await()
                .map { it.toReview() }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun submitReply(reviewId: String, reply: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION).document(reviewId)
                .update("reply", reply, "replyAt", System.currentTimeMillis())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleReviewHidden(reviewId: String, isHidden: Boolean): Result<Unit> {
        return try {
            firestore.collection(COLLECTION).document(reviewId)
                .update("isHidden", isHidden)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toReview(): Review {
        return Review(
            reviewId = getString("reviewId") ?: "",
            orderId = getString("orderId") ?: "",
            productId = getString("productId") ?: "",
            userId = getString("userId") ?: "",
            rating = getDouble("rating")?.toFloat() ?: 0f,
            comment = getString("comment") ?: "",
            createdAt = getLong("createdAt") ?: 0L,
            reply = getString("reply") ?: "",
            replyAt = getLong("replyAt") ?: 0L,
            imageUrls = (get("imageUrls") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
            isHidden = getBoolean("isHidden") ?: false
        )
    }
}
