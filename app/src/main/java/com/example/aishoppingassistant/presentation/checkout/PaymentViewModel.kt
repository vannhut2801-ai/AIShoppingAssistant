package com.example.aishoppingassistant.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.data.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    sealed interface PaymentUiState {
        data object Idle : PaymentUiState
        data object Loading : PaymentUiState
        data class WebView(val url: String, val completionMarker: String) : PaymentUiState
        data object Success : PaymentUiState
        data class Error(val message: String) : PaymentUiState
    }

    private val _uiState = MutableStateFlow<PaymentUiState>(PaymentUiState.Idle)
    val uiState: StateFlow<PaymentUiState> = _uiState

    fun startPayment(method: String, amount: Long, orderId: String) {
        if (method == "COD") {
            _uiState.value = PaymentUiState.Success
            return
        }
        viewModelScope.launch {
            _uiState.value = PaymentUiState.Loading
            val description = "Thanh toán đơn hàng $orderId"
            when (method) {
                "MoMo" -> paymentRepository.createMoMoPayment(amount, orderId, description)
                    .onSuccess { result ->
                        _uiState.value = PaymentUiState.WebView(result.payUrl, "payment-result")
                    }
                    .onFailure { e ->
                        _uiState.value = PaymentUiState.Error(e.message ?: "Lỗi tạo thanh toán MoMo")
                    }

                "ZaloPay" -> paymentRepository.createZaloPayOrder(amount, orderId, description)
                    .onSuccess { result ->
                        _uiState.value = PaymentUiState.WebView(result.orderUrl, "payment-result")
                    }
                    .onFailure { e ->
                        _uiState.value = PaymentUiState.Error(e.message ?: "Lỗi tạo thanh toán ZaloPay")
                    }

                else -> _uiState.value = PaymentUiState.Error("Phương thức thanh toán không hợp lệ")
            }
        }
    }

    fun onWebViewFinished() {
        _uiState.value = PaymentUiState.Success
    }

    fun reset() {
        _uiState.value = PaymentUiState.Idle
    }
}
