package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.AppNotification
import com.example.aishoppingassistant.domain.repository.NotificationRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : NotificationRepository {

    companion object {
        private const val COLLECTION = "notifications"
    }

    override suspend fun getNotifications(userId: String): List<AppNotification> {
        return try {
            firestore.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .map { it.toNotification() }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun markAsRead(notificationId: String) {
        try {
            firestore.collection(COLLECTION).document(notificationId)
                .update("isRead", true)
                .await()
        } catch (_: Exception) { }
    }

    override suspend fun markAllAsRead(userId: String) {
        try {
            val snapshot = firestore.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            val batch = firestore.batch()
            for (doc in snapshot.documents) {
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()
        } catch (_: Exception) { }
    }

    override suspend fun getUnreadCount(userId: String): Int {
        return try {
            val snapshot = firestore.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            snapshot.size()
        } catch (e: Exception) {
            0
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toNotification(): AppNotification {
        return AppNotification(
            id = id,
            title = getString("title") ?: "",
            message = getString("message") ?: "",
            type = getString("type") ?: "general",
            orderId = getString("orderId"),
            isRead = getBoolean("isRead") ?: false,
            createdAt = getLong("createdAt") ?: 0
        )
    }
}
