package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : ProductRepository {

    private val productsCollection = firestore.collection("products")

    override fun getProducts(category: String?): Flow<List<Product>> {
        return callbackFlow {
            val query = if (category != null) {
                productsCollection.whereEqualTo("category", category)
            } else {
                productsCollection
            }
            val listener = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toProduct()
                } ?: emptyList()
                trySend(products)
            }
            awaitClose { listener.remove() }
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return callbackFlow {
            val listener = productsCollection.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val allProducts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toProduct()
                } ?: emptyList()
                val filtered = allProducts.filter { product ->
                    product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.brand.contains(query, ignoreCase = true)
                }
                trySend(filtered)
            }
            awaitClose { listener.remove() }
        }
    }

    override suspend fun getProductById(id: String): Product? {
        return productsCollection.document(id).get().await().toProduct()
    }

    override suspend fun getProductByBarcode(barcode: String): Product? {
        val result = productsCollection
            .whereEqualTo("barcode", barcode)
            .limit(1)
            .get()
            .await()
        return result.documents.firstOrNull()?.toProduct()
    }

    override suspend fun addProduct(product: Product, imageBytes: List<ByteArray>?): Result<Product> {
        return try {
            val productId = product.id.ifBlank { UUID.randomUUID().toString() }
            val imageUrls = mutableListOf<String>()

            if (!imageBytes.isNullOrEmpty()) {
                imageBytes.forEachIndexed { index, bytes ->
                    val storageRef = storage.reference.child("product_images/${productId}_$index.jpg")
                    storageRef.putBytes(bytes).await()
                    imageUrls.add(storageRef.downloadUrl.await().toString())
                }
            }

            val productData = product.copy(id = productId, imageUrls = imageUrls)
            val map = productToMap(productData)
            productsCollection.document(productId).set(map).await()
            Result.success(productData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProduct(product: Product, imageBytes: List<ByteArray>?): Result<Product> {
        return try {
            val imageUrls = product.imageUrls.toMutableList()

            if (!imageBytes.isNullOrEmpty()) {
                imageBytes.forEachIndexed { index, bytes ->
                    val storageRef = storage.reference.child("product_images/${product.id}_$index.jpg")
                    storageRef.putBytes(bytes).await()
                    val url = storageRef.downloadUrl.await().toString()
                    if (index < imageUrls.size) imageUrls[index] = url else imageUrls.add(url)
                }
            }

            val productData = product.copy(imageUrls = imageUrls)
            val map = productToMap(productData)
            productsCollection.document(product.id).set(map).await()
            Result.success(productData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStock(productId: String, newStock: Int): Result<Unit> {
        return try {
            productsCollection.document(productId).update("stockCount", newStock).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            try {
                // Delete all product images (legacy + multi-image)
                val storageRef = storage.reference.child("product_images/$productId.jpg")
                storageRef.delete().await()
            } catch (_: Exception) { }
            // Also attempt to delete multi-image files (best-effort, may not exist)
            for (i in 0..9) {
                try { storage.reference.child("product_images/${productId}_$i.jpg").delete().await() } catch (_: Exception) { }
            }
            productsCollection.document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Convert Product ↔ Firestore Map ──────────────────────────

    private fun productToMap(product: Product): Map<String, Any?> {
        return mapOf(
            "id" to product.id,
            "name" to product.name,
            "description" to product.description,
            "price" to product.price,
            "imageUrl" to product.imageUrl,
            "imageUrls" to product.imageUrls,
            "category" to product.category,
            "brand" to product.brand,
            "rating" to product.rating,
            "stockCount" to product.stockCount,
            "barcode" to product.barcode
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toProduct(): Product? {
        val data = data ?: return null
        return Product(
            id = data["id"] as? String ?: id,
            name = data["name"] as? String ?: "",
            description = data["description"] as? String ?: "",
            price = (data["price"] as? Number)?.toDouble() ?: 0.0,
            imageUrl = data["imageUrl"] as? String ?: "",
            imageUrls = (data["imageUrls"] as? List<*>)?.filterIsInstance<String>()?.ifEmpty {
                // fallback: migrate legacy single imageUrl to imageUrls
                val legacyUrl = data["imageUrl"] as? String
                if (!legacyUrl.isNullOrBlank()) listOf(legacyUrl) else emptyList()
            } ?: emptyList(),
            category = data["category"] as? String ?: "",
            brand = data["brand"] as? String ?: "",
            rating = (data["rating"] as? Number)?.toFloat() ?: 0f,
            stockCount = (data["stockCount"] as? Number)?.toInt() ?: 0,
            barcode = data["barcode"] as? String
        )
    }
}
