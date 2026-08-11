package com.example.aishoppingassistant.presentation.products.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.example.aishoppingassistant.domain.usecase.AddToCartUseCase
import com.example.aishoppingassistant.domain.usecase.GetProductByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _product = MutableStateFlow<Product?>(null)
    val product = _product.asStateFlow()

    private val _relatedProducts = MutableStateFlow<List<Product>>(emptyList())
    val relatedProducts = _relatedProducts.asStateFlow()

    private val _event = MutableSharedFlow<DetailEvent>()
    val event = _event.asSharedFlow()

    private var quantity = 1

    init {
        val productId = savedStateHandle.get<String>("productId")
        if (productId != null) loadProduct(productId)
    }

    private fun loadProduct(productId: String) {
        viewModelScope.launch {
            _product.value = getProductByIdUseCase(productId)
            _product.value?.category?.let { category ->
                productRepository.getProducts(category).collect { all ->
                    _relatedProducts.value = all.filter { it.id != productId }.take(6)
                }
            }
        }
    }

    fun increaseQuantity() { quantity++; _product.value?.let { _product.value = it } }
    fun decreaseQuantity() { if (quantity > 1) { quantity--; _product.value?.let { _product.value = it } } }

    fun addToCart() {
        viewModelScope.launch {
            _product.value?.let {
                addToCartUseCase(it, quantity)
                _event.emit(DetailEvent.AddedToCart)
            }
        }
    }

    sealed class DetailEvent {
        object AddedToCart : DetailEvent()
    }
}
