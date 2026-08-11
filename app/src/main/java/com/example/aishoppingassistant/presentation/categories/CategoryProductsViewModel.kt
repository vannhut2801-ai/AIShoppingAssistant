package com.example.aishoppingassistant.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadCategory(category: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val cat = if (category == "All Products") null else category
            productRepository.getProducts(cat)
                .catch {
                    _products.value = emptyList()
                    _isLoading.value = false
                }
                .collect {
                    _products.value = it
                    _isLoading.value = false
                }
        }
    }
}
