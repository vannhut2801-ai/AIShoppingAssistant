package com.example.aishoppingassistant.presentation.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.data.repository.UserRepository
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _wishlistProducts = MutableStateFlow<List<Product>>(emptyList())
    val wishlistProducts: StateFlow<List<Product>> = _wishlistProducts.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _wishlistIds = MutableStateFlow<List<String>>(emptyList())

    init {
        loadWishlist()
    }

    private fun loadWishlist() {
        viewModelScope.launch {
            _isLoading.value = true
            userRepository.getCurrentUser().collect { user ->
                val ids = user?.wishlistIds ?: emptyList()
                _wishlistIds.value = ids

                if (ids.isEmpty()) {
                    _wishlistProducts.value = emptyList()
                    _isLoading.value = false
                } else {
                    val products = ids.mapNotNull { id ->
                        productRepository.getProductById(id)
                    }
                    _wishlistProducts.value = products
                    _isLoading.value = false
                }
            }
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            val currentIds = _wishlistIds.value.toMutableList()
            if (currentIds.contains(productId)) {
                currentIds.remove(productId)
                _wishlistProducts.value = _wishlistProducts.value.filter { it.id != productId }
            } else {
                currentIds.add(productId)
                productRepository.getProductById(productId)?.let { product ->
                    _wishlistProducts.value = _wishlistProducts.value + product
                }
            }
            _wishlistIds.value = currentIds
            userRepository.updateWishlist(currentIds)
        }
    }

    fun isInWishlist(productId: String): Boolean {
        return _wishlistIds.value.contains(productId)
    }
}
