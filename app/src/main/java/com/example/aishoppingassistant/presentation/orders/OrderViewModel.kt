package com.example.aishoppingassistant.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.domain.usecase.CancelOrderUseCase
import com.example.aishoppingassistant.domain.usecase.GetCurrentUserIdUseCase
import com.example.aishoppingassistant.domain.usecase.GetOrdersByStatusUseCase
import com.example.aishoppingassistant.domain.usecase.GetUserOrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val getUserOrdersUseCase: GetUserOrdersUseCase,
    private val getOrdersByStatusUseCase: GetOrdersByStatusUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow("ALL")
    val selectedTab = _selectedTab.asStateFlow()

    val orders = _selectedTab.flatMapLatest { tab ->
        val userId = getCurrentUserIdUseCase() ?: return@flatMapLatest flowOf(emptyList())
        if (tab == "ALL") getUserOrdersUseCase(userId)
        else getOrdersByStatusUseCase(userId, OrderStatus.valueOf(tab))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tabs = listOf("ALL", "PENDING", "CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED")

    fun selectTab(tab: String) {
        _selectedTab.value = tab
    }

    fun cancelOrder(order: Order) {
        viewModelScope.launch {
            cancelOrderUseCase(order)
        }
    }
}
