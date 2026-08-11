package com.example.aishoppingassistant.presentation.products.list

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProductListViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    val products = _selectedCategory.flatMapLatest { category ->
        getProductsUseCase(category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories = listOf(
        null to context.getString(R.string.orders_all),
        "electronics" to context.getString(R.string.category_electronics),
        "fashion" to context.getString(R.string.category_fashion),
        "home" to context.getString(R.string.str_nhà_cửa_đời_sống_31be62),
        "beauty" to context.getString(R.string.category_beauty),
        "sports" to context.getString(R.string.category_sports),
        "books" to context.getString(R.string.category_books)
    )

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _selectedCategory.value = _selectedCategory.value
            _isRefreshing.value = false
        }
    }
}
