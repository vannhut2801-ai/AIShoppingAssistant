package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.ChatMessage
import com.example.aishoppingassistant.domain.repository.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ChatRepository {

    companion object {
        private const val COLLECTION = "chats"
    }

    override suspend fun sendMessage(chatMessage: ChatMessage): Result<Unit> {
        return try {
            val data = hashMapOf(
                "userId" to chatMessage.userId,
                "message" to chatMessage.message,
                "timestamp" to (chatMessage.timestamp.takeIf { it > 0 } ?: System.currentTimeMillis()),
                "isAdmin" to chatMessage.isAdmin
            )
            firestore.collection(COLLECTION).add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMessages(userId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = firestore.collection(COLLECTION)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.map { doc ->
                    ChatMessage(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        message = doc.getString("message") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        isAdmin = doc.getBoolean("isAdmin") ?: false
                    )
                }?.sortedBy { it.timestamp } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    override fun getAllChats(): Flow<List<ChatMessage>> = callbackFlow {
        val listener = firestore.collection(COLLECTION)
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.map { doc ->
                    ChatMessage(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        message = doc.getString("message") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        isAdmin = doc.getBoolean("isAdmin") ?: false
                    )
                } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }
}
