package com.example.aishoppingassistant.presentation.productdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.domain.repository.CartRepository
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.example.aishoppingassistant.domain.usecase.GetProductReviewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val getProductReviewsUseCase: GetProductReviewsUseCase
) : ViewModel() {

    private val _product = MutableStateFlow<Product?>(null)
    val product: StateFlow<Product?> = _product.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _averageRating = MutableStateFlow(0f)
    val averageRating: StateFlow<Float> = _averageRating.asStateFlow()

    private val _reviewCount = MutableStateFlow(0)
    val reviewCount: StateFlow<Int> = _reviewCount.asStateFlow()

    private val _relatedProducts = MutableStateFlow<List<Product>>(emptyList())
    val relatedProducts: StateFlow<List<Product>> = _relatedProducts.asStateFlow()

    fun loadProduct(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = false
            try {
                _product.value = productRepository.getProductById(id)
                if (_product.value == null) {
                    _error.value = true
                } else {
                    loadReviews(id)
                    loadRelatedProducts(id)
                }
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadReviews(productId: String) {
        try {
            val list = getProductReviewsUseCase(productId)
            _reviews.value = list
            _reviewCount.value = list.size
            _averageRating.value = if (list.isNotEmpty()) {
                list.map { it.rating }.average().toFloat()
            } else {
                0f
            }
        } catch (e: Exception) {
            _reviews.value = emptyList()
            _reviewCount.value = 0
            _averageRating.value = 0f
        }
    }

    private fun loadRelatedProducts(productId: String) {
        _product.value?.category?.let { category ->
            viewModelScope.launch {
                try {
                    productRepository.getProducts(category).collect { all ->
                        _relatedProducts.value = all.filter { it.id != productId }.take(6)
                    }
                } catch (_: Exception) {
                    _relatedProducts.value = emptyList()
                }
            }
        }
    }

    fun addToCart(quantity: Int = 1, size: String = "", color: String = "") {
        viewModelScope.launch {
            _product.value?.let { p ->
                cartRepository.addToCart(p, quantity, size, color)
            }
        }
    }
}
