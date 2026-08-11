package com.example.aishoppingassistant.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.usecase.GetProductByBarcodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val getProductByBarcodeUseCase: GetProductByBarcodeUseCase
) : ViewModel() {

    private val _isScanning = MutableStateFlow(true)
    val isScanning = _isScanning.asStateFlow()

    private val _scanResult = MutableSharedFlow<ScanResult>()
    val scanResult = _scanResult.asSharedFlow()

    fun onBarcodeScanned(barcode: String) {
        _isScanning.value = false
        viewModelScope.launch {
            val product = getProductByBarcodeUseCase(barcode)
            if (product != null) {
                _scanResult.emit(ScanResult.ProductFound(product.id, product.name))
            } else {
                _scanResult.emit(ScanResult.NotFound(barcode))
            }
        }
    }

    fun resumeScanning() {
        _isScanning.value = true
    }

    sealed class ScanResult {
        data class ProductFound(val productId: String, val productName: String) : ScanResult()
        data class NotFound(val barcode: String) : ScanResult()
    }
}
