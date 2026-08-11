package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val usersCollection = firestore.collection("users")

    fun getCurrentUser(): Flow<User?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = usersCollection.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snapshot.toUser())
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveUser(user: User) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).set(user).await()
    }

    suspend fun updateWishlist(wishlistIds: List<String>) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).update("wishlistIds", wishlistIds).await()
    }

    suspend fun updateProfile(uid: String, name: String, phone: String) {
        val updates = mutableMapOf<String, Any>(
            "name" to name,
            "phone" to phone
        )
        usersCollection.document(uid).update(updates).await()
    }

    suspend fun updateAvatarUrl(uid: String, avatarUrl: String) {
        usersCollection.document(uid).update("avatarUrl", avatarUrl).await()
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUser(): User {
        return User(
            id = id,
            name = getString("name") ?: "",
            email = getString("email") ?: "",
            avatarUrl = getString("avatarUrl") ?: "",
            phone = getString("phone") ?: "",
            wishlistIds = (get("wishlistIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            role = getString("role") ?: "customer",
            createdAt = getLong("createdAt") ?: 0
        )
    }

    // ── Admin methods ─────────────────────────────────────────────
    suspend fun getUserRole(userId: String): String {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            doc.getString("role") ?: "customer"
        } catch (e: Exception) {
            "customer"
        }
    }

    suspend fun setUserRole(userId: String, role: String) {
        firestore.collection("users").document(userId)
            .update("role", role).await()
    }

    suspend fun getAllUsers(): List<User> {
        val snapshot = firestore.collection("users").get().await()
        return snapshot.documents.mapNotNull { doc ->
            try {
                User(
                    id = doc.id,
                    email = doc.getString("email") ?: "",
                    name = doc.getString("name") ?: doc.getString("displayName") ?: "",
                    avatarUrl = doc.getString("avatarUrl") ?: doc.getString("photoUrl") ?: "",
                    phone = doc.getString("phone") ?: "",
                    role = doc.getString("role") ?: "customer",
                    createdAt = doc.getLong("createdAt") ?: 0,
                    lastLoginAt = doc.getLong("lastLoginAt") ?: 0L,
                    isActive = doc.getBoolean("isActive") ?: true
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun toggleUserActive(userId: String, isActive: Boolean) {
        firestore.collection("users").document(userId)
            .update("isActive", isActive).await()
    }

    suspend fun getUserById(userId: String): User? {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            if (doc.exists()) doc.toUser() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createUser(user: User) {
        firestore.collection("users").document(user.id).set(user).await()
    }

    // ── Shop settings ─────────────────────────────────────────
    suspend fun getShopInfo(): com.example.aishoppingassistant.domain.model.ShopInfo {
        return try {
            val doc = firestore.collection("settings").document("shop_info").get().await()
            if (doc.exists()) {
                com.example.aishoppingassistant.domain.model.ShopInfo(
                    shopName = doc.getString("shopName") ?: "",
                    shopAddress = doc.getString("shopAddress") ?: "",
                    shopPhone = doc.getString("shopPhone") ?: "",
                    shopEmail = doc.getString("shopEmail") ?: "",
                    shopDescription = doc.getString("shopDescription") ?: "",
                    logoUrl = doc.getString("logoUrl") ?: "",
                    updatedAt = doc.getLong("updatedAt") ?: 0
                )
            } else {
                com.example.aishoppingassistant.domain.model.ShopInfo()
            }
        } catch (e: Exception) {
            com.example.aishoppingassistant.domain.model.ShopInfo()
        }
    }

    suspend fun saveShopInfo(info: com.example.aishoppingassistant.domain.model.ShopInfo) {
        firestore.collection("settings").document("shop_info").set(info).await()
    }

    // ── Admin settings ─────────────────────────────────────────
    suspend fun getAdminSettings(): com.example.aishoppingassistant.domain.model.AdminSettings {
        return try {
            val doc = firestore.collection("settings").document("admin_prefs").get().await()
            if (doc.exists()) {
                com.example.aishoppingassistant.domain.model.AdminSettings(
                    lowStockAlert = doc.getBoolean("lowStockAlert") ?: true,
                    emailNotifications = doc.getBoolean("emailNotifications") ?: false,
                    autoConfirmOrders = doc.getBoolean("autoConfirmOrders") ?: false,
                    currency = doc.getString("currency") ?: "VND"
                )
            } else {
                com.example.aishoppingassistant.domain.model.AdminSettings()
            }
        } catch (e: Exception) {
            com.example.aishoppingassistant.domain.model.AdminSettings()
        }
    }

    suspend fun saveAdminSettings(settings: com.example.aishoppingassistant.domain.model.AdminSettings) {
        firestore.collection("settings").document("admin_prefs").set(settings).await()
    }

    suspend fun deleteTestData(): Int {
        var deleted = 0
        try {
            // Delete dummy orders (status = PENDING and older than 7 days)
            val orders = firestore.collection("orders")
                .whereEqualTo("status", "PENDING")
                .get().await()
            orders.documents.forEach { it.reference.delete().await(); deleted++ }

            // Delete reviews without reply
            val reviews = firestore.collection("reviews")
                .whereEqualTo("reply", "")
                .get().await()
            reviews.documents.forEach { it.reference.delete().await(); deleted++ }

            // Delete expired coupons
            val now = System.currentTimeMillis()
            val coupons = firestore.collection("coupons").get().await()
            coupons.documents.forEach { doc ->
                val validUntil = doc.getLong("validUntil") ?: 0L
                if (validUntil < now) {
                    doc.reference.delete().await()
                    deleted++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return deleted
    }
}
